package com.example.yingyu.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.yingyu.common.Result;
import com.example.yingyu.entity.User;
import com.example.yingyu.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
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

    // ====== 新增：获取所有用户列表 ======
    @GetMapping("/user/list")
    public Result<List<User>> listUsers() {
        return Result.success(userService.list());
    }

    // ====== 新增：删除单个用户 ======
    @DeleteMapping("/user/delete/{id}")
    public Result<String> deleteUser(@PathVariable Integer id) {
        userService.removeById(id);
        return Result.success("删除成功");
    }
}