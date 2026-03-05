package com.example.yingyu.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.yingyu.common.Result;
import com.example.yingyu.entity.ListeningMaterial;
import com.example.yingyu.entity.ReadingArticle;
import com.example.yingyu.service.DeepSeekService;
import com.example.yingyu.service.ListeningMaterialService;
import com.example.yingyu.service.ReadingArticleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin/material")
public class AdminMaterialController {

    @Autowired
    private DeepSeekService deepSeekService;

    @Autowired
    private ReadingArticleService readingArticleService;

    @Autowired
    private ListeningMaterialService listeningMaterialService;

    // ================= 阅读模块（绝对原封不动） =================
    @GetMapping("/reading/list")
    public Result<List<ReadingArticle>> getReadingList(@RequestParam(required = false) String category) {
        QueryWrapper<ReadingArticle> queryWrapper = new QueryWrapper<>();
        if (category != null && !category.isEmpty()) {
            queryWrapper.eq("category", category);
        }
        queryWrapper.orderByDesc("create_time");
        return Result.success(readingArticleService.list(queryWrapper));
    }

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

    @PostMapping("/reading/add-manual")
    public Result<String> addManualArticle(@RequestBody ReadingArticle article) {
        readingArticleService.save(article);
        return Result.success("手动录入成功！");
    }

    // ================= 听力模块 =================
    @GetMapping("/listening/list")
    public Result<List<ListeningMaterial>> getListeningList(@RequestParam(required = false) String category) {
        QueryWrapper<ListeningMaterial> queryWrapper = new QueryWrapper<>();
        if (category != null && !category.isEmpty()) {
            queryWrapper.eq("category", category);
        }
        queryWrapper.orderByDesc("create_time");
        return Result.success(listeningMaterialService.list(queryWrapper));
    }

    @PostMapping("/listening/add")
    public Result<String> addListening(@RequestBody ListeningMaterial material) {
        try {
            listeningMaterialService.save(material);
            return Result.success("真实听力素材录入成功！");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("听力录入失败：" + e.getMessage());
        }
    }

    // ================= 【新增】真正的文件上传接口 =================
    @PostMapping("/listening/upload")
    public Result<String> uploadAudio(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.error("上传的文件为空！");
        }
        try {
            // 1. 获取项目根目录下的 uploads 文件夹
            String dirPath = System.getProperty("user.dir") + "/uploads/";
            File dir = new File(dirPath);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            // 2. 为了防止不同文件重名覆盖，给文件生成一个随机 UUID 名字
            String originalName = file.getOriginalFilename();
            String ext = originalName.substring(originalName.lastIndexOf("."));
            String fileName = UUID.randomUUID().toString() + ext;

            // 3. 把收到的 MP3 文件存入硬盘
            File dest = new File(dirPath + fileName);
            file.transferTo(dest);

            // 4. 返回可以访问的相对路径
            return Result.success("/uploads/" + fileName);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("文件上传失败：" + e.getMessage());
        }
    }
}