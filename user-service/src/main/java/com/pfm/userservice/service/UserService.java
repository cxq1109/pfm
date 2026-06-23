package com.pfm.userservice.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.pfm.userservice.entity.User;
import com.pfm.userservice.mapper.UserMapper;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class UserService {

    @Autowired
    private UserMapper userMapper;

    private final String SECRET_KEY = "your-super-secret-key-for-jwt-token-authentication-system-32bytes";
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    // 已登出的 Token 黑名单，存储 token → 过期时间戳
    private final Map<String, Long> tokenBlacklist = new ConcurrentHashMap<>();

    /**
     * 用户注册
     */
    public String register(User user) {
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUsername, user.getUsername());
        if (userMapper.selectOne(queryWrapper) != null) {
            throw new RuntimeException("用户名已存在");
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        userMapper.insert(user);
        return "注册成功";
    }

    /**
     * 用户登录
     */
    public String login(String username, String password) {
        // 1. 根据用户名查库
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUsername, username);
        User user = userMapper.selectOne(queryWrapper);

        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        // 2. 校验密码
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("密码错误");
        }

        // 3. 生成 JWT Token
        Key key = Keys.hmacShaKeyFor(SECRET_KEY.getBytes(StandardCharsets.UTF_8));
        return Jwts.builder()
                .setSubject(user.getId().toString())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + 86400000)) // 1天过期
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * 退出登录，将 Token 加入黑名单
     */
    public String logout(String token) {
        try {
            Claims claims = parseToken(token);
            long expiration = claims.getExpiration().getTime();
            tokenBlacklist.put(token, expiration);
            return "已退出登录";
        } catch (JwtException e) {
            throw new RuntimeException("Token 无效");
        }
    }

    /**
     * 校验 Token 是否有效（未过期且未被拉黑）
     */
    public boolean isTokenValid(String token) {
        if (tokenBlacklist.containsKey(token)) {
            return false;
        }
        try {
            parseToken(token);
            return true;
        } catch (JwtException e) {
            return false;
        }
    }

    private Claims parseToken(String token) {
        Key key = Keys.hmacShaKeyFor(SECRET_KEY.getBytes(StandardCharsets.UTF_8));
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    /**
     * 定时清理已过期的黑名单条目，每 10 分钟执行一次
     */
    @Scheduled(fixedRate = 600000)
    public void cleanExpiredTokens() {
        long now = System.currentTimeMillis();
        tokenBlacklist.entrySet().removeIf(entry -> entry.getValue() < now);
    }
}
