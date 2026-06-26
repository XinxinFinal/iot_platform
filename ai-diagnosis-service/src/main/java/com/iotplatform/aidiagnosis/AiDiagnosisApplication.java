package com.iotplatform.aidiagnosis;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;

/**
 * AI 售后智能诊断服务启动类
 *
 * @author IoT Platform
 */
@SpringBootApplication
@ComponentScan(basePackages = {"com.iotplatform"})
@MapperScan("com.iotplatform.aidiagnosis.infrastructure.mapper")
@EnableFeignClients(basePackages = "com.iotplatform.aidiagnosis.infrastructure.feign")
public class AiDiagnosisApplication {

    public static void main(String[] args) {
        SpringApplication.run(AiDiagnosisApplication.class, args);
    }
}
