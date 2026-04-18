package com.example.yingyu.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.yingyu.common.Result;
import com.example.yingyu.entity.Word;
import com.example.yingyu.service.WordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/word")
public class AdminWordController {

    @Autowired
    private WordService wordService;

    @PostMapping("/add")
    public Result<String> addWord(@RequestBody Word word) {
        wordService.save(word);
        return Result.success("单词添加成功");
    }

    @PutMapping("/update")
    public Result<String> updateWord(@RequestBody Word word) {
        wordService.updateById(word);
        return Result.success("单词修改成功");
    }

    @DeleteMapping("/delete/{id}")
    public Result<String> deleteWord(@PathVariable Long id) {
        wordService.removeById(id);
        return Result.success("单词删除成功");
    }

    @GetMapping("/list")
    public Result<Page<Word>> getWordList(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) String category) {

        Page<Word> page = new Page<>(current, size);
        QueryWrapper<Word> wrapper = new QueryWrapper<>();

        if (category != null && !category.trim().isEmpty() && !"全部".equals(category)) {
            if (category.contains("四级")) {
                category = "CET4";
            } else if (category.contains("六级")) {
                category = "CET6";
            }
            wrapper.like("category", category);
        }

        wrapper.orderByDesc("id");
        return Result.success(wordService.page(page, wrapper));
    }
}