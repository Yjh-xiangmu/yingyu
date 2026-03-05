package com.example.yingyu.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.yingyu.common.Result;
import com.example.yingyu.entity.UserWordProgress;
import com.example.yingyu.entity.Word;
import com.example.yingyu.entity.WrongQuestion;
import com.example.yingyu.service.ListeningMaterialService;
import com.example.yingyu.service.ReadingArticleService;
import com.example.yingyu.service.UserWordProgressService;
import com.example.yingyu.service.WordService;
import com.example.yingyu.service.WrongQuestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/api/stats")
public class StatsController {

    @Autowired
    private UserWordProgressService progressService;
    @Autowired
    private WordService wordService;
    @Autowired
    private WrongQuestionService wrongQuestionService;
    @Autowired
    private ReadingArticleService readingArticleService;
    @Autowired
    private ListeningMaterialService listeningMaterialService;

    /**
     * 获取用户完整学习统计数据
     */
    @GetMapping("/overview")
    public Result<Map<String, Object>> getOverview(@RequestParam Long userId) {
        Map<String, Object> data = new HashMap<>();

        // ===== 1. 单词各词书掌握进度 =====
        // 查所有分类
        QueryWrapper<Word> catQuery = new QueryWrapper<>();
        catQuery.select("DISTINCT category").isNotNull("category");
        List<String> categories = wordService.listObjs(catQuery, Object::toString);

        List<Map<String, Object>> wordProgress = new ArrayList<>();
        long totalMastered = 0;
        long totalWords = 0;

        for (String cat : categories) {
            long total = wordService.count(new QueryWrapper<Word>().eq("category", cat));
            long mastered = progressService.count(new QueryWrapper<UserWordProgress>()
                    .eq("user_id", userId).eq("category", cat).eq("status", 2));
            long needReview = progressService.count(new QueryWrapper<UserWordProgress>()
                    .eq("user_id", userId).eq("category", cat).eq("status", 1));

            Map<String, Object> item = new HashMap<>();
            item.put("category", cat);
            item.put("total", total);
            item.put("mastered", mastered);
            item.put("needReview", needReview);
            item.put("rate", total > 0 ? Math.round(mastered * 100.0 / total) : 0);
            wordProgress.add(item);

            totalMastered += mastered;
            totalWords += total;
        }
        data.put("wordProgress", wordProgress);
        data.put("totalMastered", totalMastered);
        data.put("totalWords", totalWords);

        // ===== 2. 连续打卡天数 & 累计学习天数 =====
        List<Object> learnDates = progressService.listObjs(
                new QueryWrapper<UserWordProgress>()
                        .select("DISTINCT learn_date")
                        .eq("user_id", userId)
                        .isNotNull("learn_date")
                        .orderByDesc("learn_date")
        );

        int totalDays = learnDates.size();
        int streak = 0;
        LocalDate check = LocalDate.now();
        for (Object d : learnDates) {
            LocalDate ld = LocalDate.parse(d.toString());
            if (ld.equals(check) || ld.equals(check.minusDays(streak))) {
                streak++;
                check = ld.minusDays(1);
            } else {
                break;
            }
        }
        data.put("totalDays", totalDays);
        data.put("streak", streak);

        // ===== 3. 今日已背单词数 =====
        long todayLearned = progressService.count(new QueryWrapper<UserWordProgress>()
                .eq("user_id", userId).eq("learn_date", LocalDate.now()));
        data.put("todayLearned", todayLearned);

        // ===== 4. 错题统计 =====
        long wrongTotal = wrongQuestionService.count(
                new QueryWrapper<WrongQuestion>().eq("user_id", userId));
        // 按 topic 分组统计错题数（取前5）
        List<Map<String, Object>> wrongByTopic = new ArrayList<>();
        QueryWrapper<WrongQuestion> wrongQuery = new QueryWrapper<WrongQuestion>()
                .select("topic, COUNT(*) as cnt")
                .eq("user_id", userId)
                .groupBy("topic")
                .orderByDesc("cnt")
                .last("LIMIT 5");
        wrongQuestionService.listMaps(wrongQuery).forEach(row -> {
            Map<String, Object> item = new HashMap<>();
            item.put("topic", row.get("topic"));
            item.put("count", row.get("cnt"));
            wrongByTopic.add(item);
        });
        data.put("wrongTotal", wrongTotal);
        data.put("wrongByTopic", wrongByTopic);

        // ===== 5. 听读完成情况 =====
        long readingTotal = readingArticleService.count();
        long listeningTotal = listeningMaterialService.count();
        data.put("readingTotal", readingTotal);
        data.put("listeningTotal", listeningTotal);

        return Result.success(data);
    }
}