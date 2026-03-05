package com.example.yingyu.service.impl;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.yingyu.entity.ReadingArticle;
import com.example.yingyu.mapper.ReadingArticleMapper;
import com.example.yingyu.service.ReadingArticleService;
import org.springframework.stereotype.Service;
@Service
public class ReadingArticleServiceImpl extends ServiceImpl<ReadingArticleMapper, ReadingArticle> implements ReadingArticleService {}