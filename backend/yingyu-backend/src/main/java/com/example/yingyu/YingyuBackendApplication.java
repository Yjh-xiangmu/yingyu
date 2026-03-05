package com.example.yingyu;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.core.env.Environment;

import java.net.InetAddress;

@SpringBootApplication
public class YingyuBackendApplication {

    public static void main(String[] args) {
        // 启动 SpringBoot 应用
        SpringApplication app = new SpringApplication(YingyuBackendApplication.class);
        Environment env = app.run(args).getEnvironment();

        // 获取端口号，如果没有配置则默认 8080
        String port = env.getProperty("server.port", "8080");

        try {
            // 获取本机的局域网 IP
            String ip = InetAddress.getLocalHost().getHostAddress();

            // 在控制台打印炫酷的启动成功提示和访问地址
            System.out.println("\n----------------------------------------------------------");
            System.out.println("\t🎉 EduAdmin 英语教研中台 - 后端服务启动成功！");
            System.out.println("\t------------------------------------------------------");
            System.out.println("\t💻 【本机访问】管理端地址: \thttp://localhost:" + port + "/admin/login.html");
            System.out.println("\t📱 【手机/局域网访问】地址: \thttp://" + ip + ":" + port + "/admin/login.html");
            System.out.println("----------------------------------------------------------\n");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}