package com.example.yingyu.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("reading_article")
public class ReadingArticle {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String category;
    private String title;
    private String contentJson; // 存段落的 JSON 数组
    private LocalDateTime createTime;
    private String summary;
}