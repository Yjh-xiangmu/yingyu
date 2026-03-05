package com.example.yingyu.service.impl;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.yingyu.entity.ListeningMaterial;
import com.example.yingyu.mapper.ListeningMaterialMapper;
import com.example.yingyu.service.ListeningMaterialService;
import org.springframework.stereotype.Service;
@Service
public class ListeningMaterialServiceImpl extends ServiceImpl<ListeningMaterialMapper, ListeningMaterial> implements ListeningMaterialService {}