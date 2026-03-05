package com.example.yingyu.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.yingyu.common.Result;
import com.example.yingyu.entity.UserWordProgress;
import com.example.yingyu.entity.Word;
import com.example.yingyu.service.UserWordProgressService;
import com.example.yingyu.service.WordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/study")
public class StudyController {

    @Autowired
    private WordService wordService;
    @Autowired
    private UserWordProgressService progressService;

    /**
     * 1. 获取首页详细学习数据统计 (已改为 POST 防止中文乱码)
     */
    @PostMapping("/stats")
    public Result<Map<String, Object>> getStats(@RequestBody Map<String, Object> params) {
        Long userId = Long.valueOf(params.get("userId").toString());
        String category = params.get("category").toString();

        long totalWords = wordService.count(new QueryWrapper<Word>().eq("category", category));
        long mastered = progressService.count(new QueryWrapper<UserWordProgress>()
                .eq("user_id", userId).eq("category", category).eq("status", 2));
        long needReview = progressService.count(new QueryWrapper<UserWordProgress>()
                .eq("user_id", userId).eq("category", category).eq("status", 1));
        long todayLearned = progressService.count(new QueryWrapper<UserWordProgress>()
                .eq("user_id", userId).eq("category", category).eq("learn_date", LocalDate.now()));

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalWords", totalWords);
        stats.put("mastered", mastered);
        stats.put("needReview", needReview);
        stats.put("remaining", totalWords - mastered);
        stats.put("todayLearned", todayLearned);

        return Result.success(stats);
    }

    /**
     * 2. 智能生成学习计划 (已改为 POST 防止中文乱码)
     */
    @PostMapping("/plan")
    public Result<List<Word>> getPlan(@RequestBody Map<String, Object> params) {
        Long userId = Long.valueOf(params.get("userId").toString());
        String category = params.get("category").toString();
        Integer dailyGoal = Integer.valueOf(params.get("dailyGoal").toString());

        List<Word> planWords = new ArrayList<>();

        // 步骤A：先找复习词
        List<UserWordProgress> reviewList = progressService.list(new QueryWrapper<UserWordProgress>()
                .eq("user_id", userId).eq("category", category).eq("status", 1)
                .last("LIMIT " + dailyGoal));

        if (!reviewList.isEmpty()) {
            List<Long> reviewWordIds = reviewList.stream().map(UserWordProgress::getWordId).toList();
            planWords.addAll(wordService.listByIds(reviewWordIds));
        }

        // 步骤B：用新词补齐
        int shortage = dailyGoal - planWords.size();
        if (shortage > 0) {
            List<Object> learnedWordIds = progressService.listObjs(new QueryWrapper<UserWordProgress>()
                    .select("word_id").eq("user_id", userId).eq("category", category));

            QueryWrapper<Word> newWordQuery = new QueryWrapper<>();
            newWordQuery.eq("category", category);
            if (!learnedWordIds.isEmpty()) {
                newWordQuery.notIn("id", learnedWordIds);
            }
            newWordQuery.last("LIMIT " + shortage);

            planWords.addAll(wordService.list(newWordQuery));
        }

        return Result.success(planWords);
    }

    /**
     * 3. 提交单个单词的背诵结果 (保持 POST 不变)
     */
    @PostMapping("/submit")
    public Result<?> submitResult(@RequestBody Map<String, Object> params) {
        Long userId = Long.valueOf(params.get("userId").toString());
        Long wordId = Long.valueOf(params.get("wordId").toString());
        String category = params.get("category").toString();
        Boolean isKnown = (Boolean) params.get("isKnown");

        UserWordProgress progress = progressService.getOne(new QueryWrapper<UserWordProgress>()
                .eq("user_id", userId).eq("word_id", wordId));

        if (progress == null) {
            progress = new UserWordProgress();
            progress.setUserId(userId);
            progress.setWordId(wordId);
            progress.setCategory(category);
            progress.setReviewCount(0);
        }

        progress.setLearnDate(LocalDate.now());

        if (isKnown) {
            progress.setStatus(2);
        } else {
            progress.setStatus(1);
            progress.setReviewCount(progress.getReviewCount() + 1);
        }

        progressService.saveOrUpdate(progress);
        return Result.success("记录成功");
    }
}