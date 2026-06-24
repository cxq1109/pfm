package com.pfm.aiservice.controller;

import com.pfm.aiservice.service.AiService;
import com.pfm.pfmcommon.context.UserContext;
import com.pfm.pfmcommon.result.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/ai")
public class AiController {

    @Autowired
    private AiService aiService;

    @GetMapping("/chat")
    public Result<String> chat(
            @RequestParam String month,
            @RequestParam String question,
            @RequestParam(required = false) Integer categoryId) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return Result.fail("请先登录");
        }
        String aiReply = aiService.chatWithFinanceData(userId, month, question, categoryId);
        return Result.success(aiReply);
    }
}
