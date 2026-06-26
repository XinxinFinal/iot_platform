package com.iotplatform.datacollection.infrastructure.timeseries;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * 时序数据库工厂类
 *
 * @author IoT Platform
 * @date 2026-05-10
 */
@Slf4j
@Component
public class TimeSeriesDatabaseFactory {

    @Value("${timeseries.type:clickhouse}")
    private String defaultType;

    private final ApplicationContext applicationContext;
    private final Map<String, TimeSeriesAdapter> adapters = new HashMap<>();

    public TimeSeriesDatabaseFactory(ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
    }

    /**
     * 获取指定类型的适配器
     */
    public TimeSeriesAdapter getAdapter(String type) {
        if (type == null) {
            type = defaultType;
        }

        // 从Spring容器中获取对应类型的适配器
        String beanName = type.toLowerCase() + "Adapter";
        TimeSeriesAdapter adapter = applicationContext.getBean(beanName, TimeSeriesAdapter.class);
        log.debug("获取时序数据库适配器: type={}, bean={}", type, beanName);
        return adapter;
    }

    /**
     * 获取默认适配器
     */
    public TimeSeriesAdapter getDefaultAdapter() {
        return getAdapter(defaultType);
    }

    /**
     * 获取当前配置的适配器类型
     */
    public String getCurrentType() {
        return defaultType;
    }
}