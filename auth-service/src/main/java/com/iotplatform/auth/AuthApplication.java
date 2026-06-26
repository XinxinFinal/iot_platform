package com.iotplatform.auth;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * 认证服务启动类
 *
 * @author IoT Platform
 * @date 2026-04-29
 */
@SpringBootApplication
@ComponentScan(basePackages = {"com.iotplatform"})
@MapperScan("com.iotplatform.auth.infrastructure.mapper")
public class AuthApplication {

    public static void main(String[] args) {
        SpringApplication.run(AuthApplication.class, args);
    }
}
