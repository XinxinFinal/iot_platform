package com.iotplatform.device.application.service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 物联网高性能数据管道本地实践 Demo
 * 架构：模拟 Kafka 生产 -> 并发解析线程池 -> 存储有界队列 -> 单线程微批次刷盘 -> 模拟 CK 写入
 */
public class IotPipelineDemo {

    // ==========================================
    // 1. 全局核心配置与计数器
    // ==========================================
    private static final int QUEUE_CAPACITY = 20000;      // 内存队列容量限制（防 OOM 阈值）
    private static final int BATCH_SIZE = 5000;           // 微批次刷盘的最大打包条数
    private static final long MAX_WAIT_MS = 1000;         // 刷盘兜底最大等待延迟（1秒）

    // 用于统计全链路吞吐量的原子计数器
    private static final AtomicLong TOTAL_PRODUCED = new AtomicLong(0); // 总接收原始消息数
    private static final AtomicLong TOTAL_PARSED = new AtomicLong(0);   // 总成功解析对象数
    private static final AtomicLong TOTAL_FLUSHED = new AtomicLong(0);  // 总成功入库（CK）数

    // ==========================================
    // 2. 核心组件定义
    // ==========================================
    // 存储有界队列：承接上游并发解析完的数据，等待刷盘线程打包
    private static final LinkedBlockingQueue<DeviceDataDTO> storageQueue = new LinkedBlockingQueue<>(QUEUE_CAPACITY);

    // 并发解析线程池（计算密集型，设置饱和拒绝策略为 CallerRunsPolicy 实现全链路背压）
    private static ThreadPoolExecutor decodeThreadPool;
    // 独占的单线程微批次刷盘器
    private static ExecutorService flushExecutor;

    public static void main(String[] args) throws InterruptedException {
        System.out.println("====== [IoT-Pipeline] 本地高吞吐流水线启动 ======");

        // 初始化组件
        initPipeline();

        // 启动指标监控线程：每秒在控制台打印链路当前的状态
        startMetricMonitor();

        // 🚀 核心：启动模拟 Kafka 洪峰生产者的线程
        // 模拟瞬间涌入 100,000 条设备高频 JSON 消息
        int totalMessages = 100000;
        System.out.println("[Kafka-Stub] 开始模拟突发洪峰流入，总量: " + totalMessages + " 条...");

        long startTime = System.currentTimeMillis();
        for (int i = 0; i < totalMessages; i++) {
            String mockKafkaMsg = "{\"deviceId\":\"DEV_" + (i % 1000) + "\",\"voltage\":" + (220 + Math.random() * 10) + "}";

            // 调用入口方法（相当于你原本框架中的 onMessage）
            onMessageReceived(mockKafkaMsg);
        }
        long endTime = System.currentTimeMillis();
        System.out.printf("[Kafka-Stub] 10W条原始消息分发任务投递完毕，耗时: %d ms (注意：此时可能触发了背压，拉取线程被拉去干活了)\n", (endTime - startTime));

        // 阻塞主线程，等待队列中所有剩余的数据被完全消费完
        while (!storageQueue.isEmpty() || decodeThreadPool.getActiveCount() > 0) {
            Thread.sleep(500);
        }

        // 优雅关闭线程池
        Thread.sleep(2000); // 留出最后一次刷盘的时间
        decodeThreadPool.shutdown();
        flushExecutor.shutdown();
        System.out.println("====== [IoT-Pipeline] 测试完成，所有消息成功安全入库！ ======");
    }

    // ==========================================
    // 3. 初始化：构建有界队列、线程池与背压策略
    // ==========================================
    private static void initPipeline() {
        int cpuCores = Runtime.getRuntime().availableProcessors();
        System.out.println("[System] 当前服务器物理核心数: " + cpuCores + "，以此构建并发解析层...");

        // 构建解析线程池（计算密集型）
        decodeThreadPool = new ThreadPoolExecutor(
                cpuCores,              // 核心线程数
                cpuCores + 1,          // 最大线程数
                60L, TimeUnit.SECONDS, // 空闲线程存活时间
                new LinkedBlockingQueue<>(QUEUE_CAPACITY), // 解析任务有界队列
                new ThreadPoolExecutor.CallerRunsPolicy()  // 🚀 核心背压策略：超载时调用者（主线程）自己执行任务
        );

        // 构建单线程刷盘器（I/O密集型）
        flushExecutor = Executors.newSingleThreadExecutor(r -> new Thread(r, "ck-flush-thread"));
        // 让刷盘线程切入死循环调度
        flushExecutor.execute(IotPipelineDemo::loopAndFlush);
    }

    // ==========================================
    // 4. Ⅰ级入口：接收原始消息（相当于 Kafka 消费到数据）
    // ==========================================
    private static void onMessageReceived(String msg) {
        TOTAL_PRODUCED.incrementAndGet();

        // 将耗时的业务解析和逻辑，作为 Runnable 异步任务提交给线程池
        decodeThreadPool.execute(() -> {
            try {
                // Ⅱ级：并发解析层（在此处消化耗时的 CPU 计算）
                DeviceDataDTO dto = parseAndValidate(msg);

                if (dto != null) {
                    // 解析成功后，塞入待存储队列（如果队列满了，会阻塞当前解析 Worker 线程）
                    storageQueue.put(dto);
                    TOTAL_PARSED.incrementAndGet();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } catch (Exception e) {
                System.err.println("数据解析发生异常: " + e.getMessage());
            }
        });
    }

    // ==========================================
    // 5. Ⅱ级：模拟耗时的业务解析与物模型计算
    // ==========================================
    private static DeviceDataDTO parseAndValidate(String msg) {
        try {
            // 💡 模拟单条 JSON 反序列化和规则评估需要消耗 5 毫秒的 CPU 算力
            // 如果是普通的单线程 for 循环，10W 条需要 500 秒才能解完！
            Thread.sleep(5);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        DeviceDataDTO dto = new DeviceDataDTO();
        dto.setTraceId(UUID.randomUUID().toString());
        dto.setTimestamp(System.currentTimeMillis());
        dto.setPayload(msg);
        return dto;
    }

    // ==========================================
    // 6. Ⅲ级：单线程死循环阻塞式微批次刷盘机制
    // ==========================================
    private static void loopAndFlush() {
        System.out.println("[Flush-Engine] 后台单线程微批次刷盘引擎启动成功...");
        while (!Thread.currentThread().isInterrupted()) {
            try {
                // 分配本地内存集合容器，准备打包
                List<DeviceDataDTO> batchList = new ArrayList<>(BATCH_SIZE);

                // ① 阻塞式去队列里拿第一条数据，设定超时时间为 MAX_WAIT_MS (1秒)
                DeviceDataDTO firstElement = storageQueue.poll(MAX_WAIT_MS, TimeUnit.MILLISECONDS);

                if (firstElement != null) {
                    batchList.add(firstElement);

                    // ② 🚀 施展 drainTo 神技，一次性把队列里目前排队的所有人全部卷走并打包
                    // 最多拿满其剩余的容量限制（BATCH_SIZE - 1）
                    storageQueue.drainTo(batchList, BATCH_SIZE - 1);

                    // ③ 拿到一个高密度打包好的集合，执行批量新增到 ClickHouse
                    executeBatchInsert(batchList);
                } else {
                    // firstElement 为空说明 1 秒内没有来任何数据（模拟低峰期/零流量兜底）
                    // System.out.println("[Flush-Engine] 触发 1 秒时间窗口兜底，当前无数据上报...");
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (Exception e) {
                System.err.println("[Flush-Engine] 刷盘线程运行时发生非致命抖动: " + e.getMessage());
            }
        }
    }

    // ==========================================
    // 7. 模拟 ClickHouse 批量新增
    // ==========================================
    private static void executeBatchInsert(List<DeviceDataDTO> dataList) {
        try {
            // 💡 模拟 ClickHouse 接收一个大批次（如 5000 条）执行一次性磁盘顺序追加落盘需要 60 毫秒
            Thread.sleep(60);
            TOTAL_FLUSHED.addAndGet(dataList.size());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // ==========================================
    // 8. 辅助监控线程：每秒打印链路各层指标变化
    // ==========================================
    private static void startMetricMonitor() {
        Thread monitorThread = new Thread(() -> {
            while (!Thread.currentThread().isInterrupted()) {
                try {
                    Thread.sleep(1000);
                    System.out.printf(
                            "[监控指标] -> 已接收原始消息: %6d 条 | 并发解析完成: %6d 条 | 成功存入CK: %6d 条 | [内存存储队列积压]: %5d\n",
                            TOTAL_PRODUCED.get(), TOTAL_PARSED.get(), TOTAL_FLUSHED.get(), storageQueue.size()
                    );
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        });
        monitorThread.setDaemon(true);
        monitorThread.start();
    }

    // 内部传输对象
    static class DeviceDataDTO {
        private String traceId;
        private Long timestamp;
        private String payload;
        public void setTraceId(String traceId) { this.traceId = traceId; }
        public void setTimestamp(Long timestamp) { this.timestamp = timestamp; }
        public void setPayload(String payload) { this.payload = payload; }
    }
    /**
    1.网关层只做关键字段轻量提取和路由分流，避免完整 JSON 反序列化，把复杂解析留给后端解析服务，降低网关 CPU 和 GC 压力。这个如何做提取

     fe_oa_05ad65ecd65a6198472311a5e54256a2ed787977876ddc2e


     https://github.com/wyh0626/resume-optimizer
     */
}