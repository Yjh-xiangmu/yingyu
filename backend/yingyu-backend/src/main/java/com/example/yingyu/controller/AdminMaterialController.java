package com.example.yingyu.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.yingyu.common.Result;
import com.example.yingyu.entity.ReadingArticle;
import com.example.yingyu.service.DeepSeekService;
import com.example.yingyu.service.ReadingArticleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/material")
public class AdminMaterialController {

    @Autowired
    private DeepSeekService deepSeekService;
    @Autowired
    private ReadingArticleService readingArticleService;

    // 1. 获取对应学段的文章列表
    @GetMapping("/reading/list")
    public Result<List<ReadingArticle>> getReadingList(@RequestParam(required = false) String category) {
        QueryWrapper<ReadingArticle> queryWrapper = new QueryWrapper<>();
        if (category != null && !category.isEmpty()) {
            queryWrapper.eq("category", category);
        }
        queryWrapper.orderByDesc("create_time");
        return Result.success(readingArticleService.list(queryWrapper));
    }

    // 2. AI 一键生成并保存
    @PostMapping("/reading/ai-generate")
    public Result<String> generateAndSaveArticle(@RequestBody Map<String, String> params) {
        String category = params.get("category");
        String title = params.get("title");
        try {
            ReadingArticle article = deepSeekService.generateReadingArticle(category, title);
            article.setCategory(category);
            article.setTitle(title);
            readingArticleService.save(article);
            return Result.success("生成成功！");
        } catch (Exception e) {
            return Result.error("生成失败：" + e.getMessage());
        }
    }

    // 3. 手动录入文章
    @PostMapping("/reading/add-manual")
    public Result<String> addManualArticle(@RequestBody ReadingArticle article) {
        readingArticleService.save(article);
        return Result.success("手动录入成功！");
    }
    @Autowired
    private com.example.yingyu.service.ListeningMaterialService listeningMaterialService;

    // 获取听力列表
    @GetMapping("/listening/list")
    public Result<java.util.List<com.example.yingyu.entity.ListeningMaterial>> getListeningList(@RequestParam(required = false) String category) {
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<com.example.yingyu.entity.ListeningMaterial> queryWrapper = new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        if (category != null && !category.isEmpty()) {
            queryWrapper.eq("category", category);
        }
        queryWrapper.orderByDesc("create_time");
        return Result.success(listeningMaterialService.list(queryWrapper));
    }

    // AI 一键生成听力考题
    @PostMapping("/listening/ai-generate")
    public Result<String> generateAndSaveListening(@RequestBody Map<String, String> params) {
        String category = params.get("category");
        String title = params.get("title");
        try {
            com.example.yingyu.entity.ListeningMaterial material = deepSeekService.generateListeningMaterial(category, title);
            material.setCategory(category);
            material.setTitle(title);
            listeningMaterialService.save(material);
            return Result.success("听力生成成功！");
        } catch (Exception e) {
            return Result.error("听力生成失败：" + e.getMessage());
        }
    }
}