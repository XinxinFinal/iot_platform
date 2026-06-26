package com.iotplatform.datacollection;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * 数据采集服务启动类
 *
 * @author IoT Platform
 * @date 2026-05-10
 */
@SpringBootApplication
@ComponentScan(basePackages = {"com.iotplatform"})
@MapperScan("com.iotplatform.datacollection.infrastructure.mapper")
public class DataCollectionApplication {

    public static void main(String[] args) {
        SpringApplication.run(DataCollectionApplication.class, args);
    }
}