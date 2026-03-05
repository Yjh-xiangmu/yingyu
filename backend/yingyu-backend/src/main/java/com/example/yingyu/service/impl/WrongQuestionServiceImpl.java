package com.example.yingyu.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.yingyu.entity.WrongQuestion;
import com.example.yingyu.mapper.WrongQuestionMapper;
import com.example.yingyu.service.WrongQuestionService;
import org.springframework.stereotype.Service;

@Service
public class WrongQuestionServiceImpl extends ServiceImpl<WrongQuestionMapper, WrongQuestion> implements WrongQuestionService {
}