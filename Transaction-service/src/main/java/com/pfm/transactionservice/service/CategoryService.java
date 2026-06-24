package com.pfm.transactionservice.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.pfm.transactionservice.Entity.Category;
import com.pfm.transactionservice.Mapper.CategoryMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryService {
    @Autowired
    private CategoryMapper categoryMapper;

    /**
     * 查询用户可用的所有分类（系统预设的 0 + 用户自己定义的）
     */
    public List<Category> getUserCategories(Long userId) {
        LambdaQueryWrapper<Category> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Category::getUserId, 0L) // 系统预设
                .or()
                .eq(Category::getUserId, userId); // 用户自定义
        return categoryMapper.selectList(queryWrapper);
    }

    /**
     * 用户新增自定义分类标签（如：猫粮、键盘）
     */
    public String addCustomCategory(Long userId, String name) {
        // 先检查是否重名
        LambdaQueryWrapper<Category> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Category::getUserId, userId).eq(Category::getName, name);
        if (categoryMapper.selectCount(queryWrapper) > 0) {
            throw new RuntimeException("该分类标签已存在，无需重复添加");
        }
        Category category = new Category();
        category.setUserId(userId);
        category.setName(name);
        categoryMapper.insert(category);
        return "自定义分类添加成功！";
    }
}
