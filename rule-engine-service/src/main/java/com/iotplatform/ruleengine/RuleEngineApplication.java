package com.iotplatform.ruleengine;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;

/**
 * 规则引擎服务启动类
 *
 * @author IoT Platform
 * @date 2026-05-10
 */
@SpringBootApplication
@ComponentScan(basePackages = {"com.iotplatform"})
@MapperScan("com.iotplatform.ruleengine.infrastructure.mapper")
@EnableFeignClients(basePackages = "com.iotplatform.ruleengine.infrastructure.feign")
public class RuleEngineApplication {

    public static void main(String[] args) {
        SpringApplication.run(RuleEngineApplication.class, args);
    }
}