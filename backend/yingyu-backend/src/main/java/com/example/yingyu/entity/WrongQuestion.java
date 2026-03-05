package com.example.yingyu.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("wrong_question")
public class WrongQuestion {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;       // 哪个用户
    private String topic;      // 题目主题
    private String content;    // 题目内容
    private String optionA;
    private String optionB;
    private String optionC;
    private String optionD;
    private String answer;     // 正确答案
    private String analysis;   // 解析
    private String myAnswer;   // 用户选的错误答案
    private LocalDateTime createTime;
}