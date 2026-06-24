package com.pfm.aiservice.service;

import com.pfm.aiservice.feign.TransactionFeignClient;
import com.pfm.pfmcommon.result.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AiService {

    @Autowired
    private TransactionFeignClient transactionFeignClient;

    @Value("${ai.api-key}")
    private String apiKey;

    @Value("${ai.base-url}")
    private String baseUrl;

    @Value("${ai.model}")
    private String model;

    private final RestTemplate restTemplate = new RestTemplate();

    /**
     * 读取 resources 目录下的模板文件
     */
    private String loadPromptTemplate() {
        try {
            // 使用 Spring 的 ClassPathResource 读取外部文件
            ClassPathResource resource = new ClassPathResource("ai_template.txt");
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
                return reader.lines().collect(Collectors.joining("\n"));
            }
        } catch (Exception e) {
            // 如果读取失败，提供一个兜底的简单提示词
            return "你是一个理财助手。数据：{financeData}，问题：{userQuestion}";
        }
    }

    public String chatWithFinanceData(Long userId, String month, String userQuestion, Integer categoryId) {
        // 1. 远程调用记账服务，拿到用户当月的真实财务报表数据
        Result<Object> statsResult = transactionFeignClient.getMonthStats(userId, month, categoryId, 1, 10);
        String financeData = statsResult != null ? statsResult.getData().toString() : "暂无数据";

        // 2. 核心大升级：从外部文件加载提示词模板，并动态替换占位符
        String rawTemplate = loadPromptTemplate();
        String systemPrompt = rawTemplate
                .replace("{month}", month)
                .replace("{financeData}", financeData)
                .replace("{userQuestion}", userQuestion);

        // 3. 组装标准 OpenAI 规范的请求体
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", model);

        List<Map<String, String>> messages = new ArrayList<>();
        // 注意：因为我们在外部模板里已经把用户的具体问题融进系统提示词里了，
        // 这里可以直接让系统提示词作为主导，或者保持双层 messages 都可以
        messages.add(Map.of("role", "system", "content", systemPrompt));
        messages.add(Map.of("role", "user", "content", userQuestion));

        requestBody.put("messages", messages);
        requestBody.put("temperature", 0.8); // 稍微调高一点点温度，让 AI 说话更放飞自我、更有创意

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

        try {
            // 4. 向大模型平台发起网络请求
            ResponseEntity<Map> response = restTemplate.postForEntity(baseUrl + "/chat/completions", entity, Map.class);

            // 5. 解析返回内容
            List choices = (List) response.getBody().get("choices");
            Map firstChoice = (Map) choices.get(0);
            Map message = (Map) firstChoice.get("message");
            return (String) message.get("content");

        } catch (Exception e) {
            return "AI 助手暂时走神了，原因: " + e.getMessage();
        }
    }
}
