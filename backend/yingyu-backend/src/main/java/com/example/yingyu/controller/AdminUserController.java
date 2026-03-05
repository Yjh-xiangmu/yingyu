package com.example.yingyu.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.yingyu.common.Result;
import com.example.yingyu.entity.User;
import com.example.yingyu.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminUserController {

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public Result<User> login(@RequestBody Map<String, String> params) {
        String username = params.get("username");
        String password = params.get("password");

        // 查询数据库中账号密码匹配，且 role = 1 (超级管理员) 的用户
        User admin = userService.getOne(new QueryWrapper<User>()
                .eq("username", username)
                .eq("password", password)
                .eq("role", 1));

        if (admin != null) {
            return Result.success(admin);
        } else {
            return Result.error("用户名或密码错误，或无管理员权限");
        }
    }
}