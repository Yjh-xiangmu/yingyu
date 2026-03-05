package com.example.yingyu.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("user_word_progress")
public class UserWordProgress {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long wordId;
    private String category;

    // 状态：0-新词(其实没存的时候就是新词), 1-学习中(需复习), 2-已掌握
    private Integer status;

    private LocalDate learnDate; // 记录最近一次学习/复习的日期 (精确到天)
    private Integer reviewCount; // 复习次数，错得越多复习次数越高
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}