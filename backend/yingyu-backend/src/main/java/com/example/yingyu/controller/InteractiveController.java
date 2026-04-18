package com.example.yingyu.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.yingyu.common.Result;
import com.example.yingyu.entity.Favorite;
import com.example.yingyu.entity.Comment;
import com.example.yingyu.entity.Feedback;
import com.example.yingyu.entity.ReadingArticle;
import com.example.yingyu.entity.ListeningMaterial;
import com.example.yingyu.service.FavoriteService;
import com.example.yingyu.service.CommentService;
import com.example.yingyu.service.FeedbackService;
import com.example.yingyu.service.ReadingArticleService;
import com.example.yingyu.service.ListeningMaterialService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/interactive")
public class InteractiveController {

    @Autowired
    private FavoriteService favoriteService;
    @Autowired
    private CommentService commentService;
    @Autowired
    private FeedbackService feedbackService;
    @Autowired
    private ReadingArticleService readingArticleService;
    @Autowired
    private ListeningMaterialService listeningMaterialService;

    // --- 收藏功能 ---
    @PostMapping("/favorite/add")
    public Result<String> addFavorite(@RequestBody Favorite favorite) {
        if (favorite.getTargetId() == null) {
            return Result.error("未能获取到内容的ID，请返回上一页重试");
        }
        favoriteService.save(favorite);
        return Result.success("收藏成功");
    }

    @DeleteMapping("/favorite/remove")
    public Result<String> removeFavorite(@RequestParam Long id) {
        favoriteService.removeById(id);
        return Result.success("已取消收藏");
    }

    // 重点修改这里：不仅查出收藏记录，还要去连表查出具体的标题和内容！
    @GetMapping("/favorite/list")
    public Result<List<Map<String, Object>>> getMyFavorites(@RequestParam Long userId, @RequestParam(required = false) Integer targetType) {
        QueryWrapper<Favorite> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId);
        if (targetType != null) {
            wrapper.eq("target_type", targetType);
        }
        wrapper.orderByDesc("create_time");
        List<Favorite> favorites = favoriteService.list(wrapper);

        List<Map<String, Object>> resultList = new ArrayList<>();
        for (Favorite fav : favorites) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", fav.getId()); // 这是收藏记录本身的ID，用于取消收藏
            map.put("targetType", fav.getTargetType());

            // 处理一下时间格式，去掉中间的 'T' 和后面的毫秒
            String timeStr = fav.getCreateTime() != null ? fav.getCreateTime().toString().replace("T", " ") : "";
            if(timeStr.contains(".")) timeStr = timeStr.substring(0, timeStr.indexOf("."));
            map.put("createTime", timeStr);

            if (fav.getTargetType() == 1) {
                // 1代表阅读，去查文章表
                ReadingArticle article = readingArticleService.getById(fav.getTargetId());
                if (article != null) {
                    map.put("title", article.getTitle());
                    map.put("summary", article.getSummary());
                } else {
                    map.put("title", "该文章已下架或被删除");
                }
            } else if (fav.getTargetType() == 2) {
                // 2代表听力，去查听力表
                ListeningMaterial material = listeningMaterialService.getById(fav.getTargetId());
                if (material != null) {
                    map.put("title", material.getTitle());
                } else {
                    map.put("title", "该听力素材已下架");
                }
            }
            resultList.add(map);
        }
        return Result.success(resultList);
    }

    // --- 评论功能 ---
    @PostMapping("/comment/add")
    public Result<String> addComment(@RequestBody Comment comment) {
        commentService.save(comment);
        return Result.success("评论发布成功");
    }

    @GetMapping("/comment/list")
    public Result<List<Comment>> getComments(@RequestParam Long targetId, @RequestParam Integer targetType) {
        QueryWrapper<Comment> wrapper = new QueryWrapper<>();
        wrapper.eq("target_id", targetId).eq("target_type", targetType).orderByDesc("create_time");
        return Result.success(commentService.list(wrapper));
    }

    // --- 用户反馈功能 ---
    @PostMapping("/feedback/submit")
    public Result<String> submitFeedback(@RequestBody Feedback feedback) {
        feedbackService.save(feedback);
        return Result.success("感谢您的反馈");
    }
}