package com.example.yingyu.service.impl;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.yingyu.entity.Favorite;
import com.example.yingyu.mapper.FavoriteMapper;
import com.example.yingyu.service.FavoriteService;
import org.springframework.stereotype.Service;

@Service
public class FavoriteServiceImpl extends ServiceImpl<FavoriteMapper, Favorite> implements FavoriteService {}