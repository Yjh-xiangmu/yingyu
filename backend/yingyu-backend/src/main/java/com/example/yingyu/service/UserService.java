package com.example.yingyu.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.yingyu.entity.User;

public interface UserService extends IService<User> {
    User wxLogin(String code); // 微信登录的核心方法
}