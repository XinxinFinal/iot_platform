package com.iotplatform.framework.rpc;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.netty.shaded.io.grpc.netty.NettyChannelBuilder;
import io.grpc.netty.shaded.io.netty.channel.ChannelOption;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * gRPC 客户端配置
 *
 * @author IoT Platform
 * @date 2026-04-29
 */
@Slf4j
@Configuration
public class GrpcClientConfig {

    @Value("${grpc.connect-timeout:5000}")
    private Integer connectTimeout;

    @Value("${grpc.read-timeout:10000}")
    private Integer readTimeout;

    @Value("${grpc.write-timeout:10000}")
    private Integer writeTimeout;

    /**
     * 获取或创建 gRPC Channel 管理器
     */
    @Bean
    public GrpcChannelManager grpcChannelManager() {
        return new GrpcChannelManager(connectTimeout, readTimeout, writeTimeout);
    }

    /**
     * gRPC Channel 管理器
     */
    public static class GrpcChannelManager {

        private final Integer connectTimeout;
        private final Integer readTimeout;
        private final Integer writeTimeout;
        private final Map<String, ManagedChannel> channels = new ConcurrentHashMap<>();

        public GrpcChannelManager(Integer connectTimeout, Integer readTimeout, Integer writeTimeout) {
            this.connectTimeout = connectTimeout;
            this.readTimeout = readTimeout;
            this.writeTimeout = writeTimeout;
        }

        /**
         * 获取 Channel
         */
        public ManagedChannel getChannel(String host, int port) {
            String key = host + ":" + port;
            return channels.computeIfAbsent(key, k -> createChannel(host, port));
        }

        /**
         * 创建 Channel
         */
        private ManagedChannel createChannel(String host, int port) {
            log.info("创建gRPC Channel: host={}, port={}", host, port);
            return NettyChannelBuilder
                    .forAddress(host, port)
                    .usePlaintext()
                    // 设置 Netty 底层的连接超时时间（单位：毫秒）
                    .withOption(ChannelOption.CONNECT_TIMEOUT_MILLIS, connectTimeout)
                    .build();
        }

        /**
         * 关闭 Channel
         */
        public void shutdownChannel(String host, int port) {
            String key = host + ":" + port;
            ManagedChannel channel = channels.remove(key);
            if (channel != null && !channel.isShutdown()) {
                try {
                    channel.shutdown().awaitTermination(5, TimeUnit.SECONDS);
                    log.info("关闭gRPC Channel: {}", key);
                } catch (InterruptedException e) {
                    log.warn("关闭gRPC Channel异常: {}", key, e);
                }
            }
        }

        /**
         * 关闭所有 Channel
         */
        public void shutdownAll() {
            channels.forEach((key, channel) -> {
                if (!channel.isShutdown()) {
                    try {
                        channel.shutdown().awaitTermination(5, TimeUnit.SECONDS);
                    } catch (InterruptedException e) {
                        log.warn("关闭gRPC Channel异常: {}", key, e);
                    }
                }
            });
            channels.clear();
        }
    }
}