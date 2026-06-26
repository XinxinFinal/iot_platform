package com.iotplatform.virtualdevice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 虚拟设备服务启动类
 */
@SpringBootApplication(scanBasePackages = "com.iotplatform")
@EnableScheduling
public class VirtualDeviceApplication {

    public static void main(String[] args) {
        SpringApplication.run(VirtualDeviceApplication.class, args);
    }
}