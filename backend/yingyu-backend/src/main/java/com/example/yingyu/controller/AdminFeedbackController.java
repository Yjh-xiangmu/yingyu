package com.example.yingyu.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.yingyu.common.Result;
import com.example.yingyu.entity.Feedback;
import com.example.yingyu.service.FeedbackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/feedback")
public class AdminFeedbackController {

    @Autowired
    private FeedbackService feedbackService;

    @GetMapping("/list")
    public Result<List<Feedback>> getFeedbackList() {
        QueryWrapper<Feedback> wrapper = new QueryWrapper<>();
        wrapper.orderByDesc("create_time");
        return Result.success(feedbackService.list(wrapper));
    }

    @DeleteMapping("/delete/{id}")
    public Result<String> deleteFeedback(@PathVariable Long id) {
        feedbackService.removeById(id);
        return Result.success("删除成功");
    }
}