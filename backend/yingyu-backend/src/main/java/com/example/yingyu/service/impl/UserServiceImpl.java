package com.example.yingyu.service.impl;

import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.yingyu.config.WechatConfig;
import com.example.yingyu.entity.User;
import com.example.yingyu.mapper.UserMapper;
import com.example.yingyu.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Autowired
    private WechatConfig wechatConfig;

    @Override
    public User wxLogin(String code) {
        // 1. 向微信服务器发送请求，用 code 换取 openid
        String url = "https://api.weixin.qq.com/sns/jscode2session?appid=" + wechatConfig.getAppid() +
                "&secret=" + wechatConfig.getSecret() +
                "&js_code=" + code +
                "&grant_type=authorization_code";

        String response = HttpUtil.get(url);
        JSONObject jsonObject = JSONUtil.parseObj(response);
        String openid = jsonObject.getStr("openid");

        if (openid == null) {
            throw new RuntimeException("微信登录失败，无法获取openid");
        }

        // 2. 去数据库查询这个 openid 是否存在
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("openid", openid);
        User user = this.getOne(queryWrapper);

        // 3. 如果是新用户，自动帮他注册
        if (user == null) {
            user = new User();
            user.setOpenid(openid);
            user.setUsername("wx_" + System.currentTimeMillis()); // 随机生成个用户名
            user.setPassword(""); // 微信登录不需要密码
            user.setNickname("微信用户");
            user.setRole(0);
            this.save(user); // MyBatis-Plus 自动保存到数据库
        }

        // 4. 返回用户信息给前端
        return user;
    }
}