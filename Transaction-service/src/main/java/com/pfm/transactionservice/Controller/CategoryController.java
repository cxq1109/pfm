package com.pfm.transactionservice.Controller;

import com.pfm.pfmcommon.result.Result;
import com.pfm.transactionservice.Entity.Category;
import com.pfm.transactionservice.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/transaction/category")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    // 1. 获取我的所有可用分类
    @GetMapping("/list")
    public Result<List<Category>> listCategories(@RequestParam Long userId) {
        return Result.success(categoryService.getUserCategories(userId));
    }

    // 2. 增加我自己的个性化标签
    @PostMapping("/addCustom")
    public Result<String> addCustom(@RequestParam Long userId, @RequestParam String name) {
        try {
            String msg = categoryService.addCustomCategory(userId, name);
            return Result.success(msg);
        } catch (Exception e) {
            return Result.fail(e.getMessage());
        }
    }
}
