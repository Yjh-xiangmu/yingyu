package com.example.yingyu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.yingyu.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}