package com.iotplatform.foundation;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication(scanBasePackages = "com.iotplatform")
@EnableDiscoveryClient
@MapperScan("com.iotplatform.foundation.infrastructure.mapper")
public class FoundationServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(FoundationServiceApplication.class, args);
    }
}