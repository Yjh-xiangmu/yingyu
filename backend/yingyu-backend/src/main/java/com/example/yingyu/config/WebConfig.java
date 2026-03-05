package com.example.yingyu.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.File;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 获取项目根目录，也就是文件即将上传到的位置
        String path = System.getProperty("user.dir") + "/uploads/";
        File dir = new File(path);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        // 把网络请求 /uploads/** 映射到硬盘的 uploads 文件夹
        registry.addResourceHandler("/uploads/**").addResourceLocations("file:" + path);
    }
}