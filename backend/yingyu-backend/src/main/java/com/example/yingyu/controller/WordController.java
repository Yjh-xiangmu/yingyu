package com.example.yingyu.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.yingyu.common.Result;
import com.example.yingyu.entity.Word;
import com.example.yingyu.service.WordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.example.yingyu.mapper.WordMapper;
import java.util.List;

@RestController
@RequestMapping("/api/word")
public class WordController {

    @Autowired
    private WordService wordService;
    @Autowired
    private WordMapper wordMapper;

    // ====== 新增：查询当前用户已背诵的单词 ======
    @GetMapping("/learned")
    public Result<List<Word>> getLearnedWords(@RequestParam("userId") Long userId) {
        List<Word> list = wordMapper.getLearnedWordsByUserId(userId);
        return Result.success(list);
    }
    /**
     * 获取所有词库分类列表
     */
    @GetMapping("/categories")
    public Result<List<String>> getCategories() {
        // 使用 QueryWrapper 查询去重后的分类名
        QueryWrapper<Word> queryWrapper = new QueryWrapper<>();
        queryWrapper.select("DISTINCT category").isNotNull("category");

        List<String> categories = wordService.listObjs(queryWrapper, Object::toString);
        return Result.success(categories);
    }

    /**
     * 分页获取某个分类下的单词
     * @param current 当前页码 (默认第一页)
     * @param size 每页数量 (默认20条)
     * @param category 词库分类名 (可选)
     */
    @GetMapping("/list")
    public Result<Page<Word>> getWordList(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) String category) {

        // 构造分页对象
        Page<Word> page = new Page<>(current, size);

        // 构造查询条件
        QueryWrapper<Word> queryWrapper = new QueryWrapper<>();
        if (category != null && !category.isEmpty()) {
            queryWrapper.eq("category", category);
        }

        // 执行分页查询
        Page<Word> wordPage = wordService.page(page, queryWrapper);
        return Result.success(wordPage);
    }
}