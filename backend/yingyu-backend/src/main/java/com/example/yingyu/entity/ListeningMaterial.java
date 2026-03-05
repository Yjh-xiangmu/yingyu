package com.example.yingyu.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("listening_material")
public class ListeningMaterial {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String category;
    private String title;
    private String coverImg;
    private String audioUrl;
    private String subtitlesJson; // 存滚动字幕的 JSON 数组
    private LocalDateTime createTime;
}