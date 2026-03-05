package com.example.yingyu.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.yingyu.entity.UserWordProgress;
import com.example.yingyu.mapper.UserWordProgressMapper;
import com.example.yingyu.service.UserWordProgressService;
import org.springframework.stereotype.Service;

@Service
public class UserWordProgressServiceImpl extends ServiceImpl<UserWordProgressMapper, UserWordProgress> implements UserWordProgressService {
}