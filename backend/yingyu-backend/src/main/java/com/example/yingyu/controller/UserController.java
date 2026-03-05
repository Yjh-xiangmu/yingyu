package com.example.yingyu.controller;

import com.example.yingyu.common.Result;
import com.example.yingyu.entity.User;
import com.example.yingyu.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/wxLogin")
    public Result<User> wxLogin(@RequestBody Map<String, String> requestData) {
        String code = requestData.get("code");
        if (code == null || code.isEmpty()) {
            return Result.error("code不能为空");
        }

        try {
            User user = userService.wxLogin(code);
            return Result.success(user);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}