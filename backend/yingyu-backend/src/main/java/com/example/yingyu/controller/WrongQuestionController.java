package com.example.yingyu.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.yingyu.common.Result;
import com.example.yingyu.entity.WrongQuestion;
import com.example.yingyu.service.WrongQuestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/wrong")
public class WrongQuestionController {

    @Autowired
    private WrongQuestionService wrongQuestionService;

    /**
     * 1. 上报一道错题（答错时小程序端调用）
     */
    @PostMapping("/add")
    public Result<String> addWrongQuestion(@RequestBody WrongQuestion wrongQuestion) {
        // 防重复：同一用户同一题目内容只保留一条（先删后存）
        wrongQuestionService.remove(new QueryWrapper<WrongQuestion>()
                .eq("user_id", wrongQuestion.getUserId())
                .eq("content", wrongQuestion.getContent()));
        wrongQuestionService.save(wrongQuestion);
        return Result.success("错题已记录");
    }

    /**
     * 2. 查询某用户的所有错题
     */
    @GetMapping("/list")
    public Result<List<WrongQuestion>> getWrongList(@RequestParam Long userId) {
        List<WrongQuestion> list = wrongQuestionService.list(
                new QueryWrapper<WrongQuestion>()
                        .eq("user_id", userId)
                        .orderByDesc("create_time")
        );
        return Result.success(list);
    }

    /**
     * 3. 删除一道错题（用户手动移出错题本）
     */
    @DeleteMapping("/delete/{id}")
    public Result<String> deleteWrongQuestion(@PathVariable Long id) {
        wrongQuestionService.removeById(id);
        return Result.success("已从错题本移除");
    }

    /**
     * 4. 查询某用户错题数量（给「我的」页面展示用）
     */
    @GetMapping("/count")
    public Result<Long> getWrongCount(@RequestParam Long userId) {
        long count = wrongQuestionService.count(
                new QueryWrapper<WrongQuestion>().eq("user_id", userId)
        );
        return Result.success(count);
    }
}