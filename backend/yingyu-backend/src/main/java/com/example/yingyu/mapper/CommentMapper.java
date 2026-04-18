package com.example.yingyu.mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.yingyu.entity.Comment;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CommentMapper extends BaseMapper<Comment> {}