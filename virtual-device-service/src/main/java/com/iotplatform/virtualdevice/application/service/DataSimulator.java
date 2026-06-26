package com.iotplatform.virtualdevice.application.service;

import com.iotplatform.virtualdevice.domain.entity.VirtualDeviceInstance;
import com.iotplatform.virtualdevice.infrastructure.protocol.DeviceProtocolAdapter;
import com.iotplatform.virtualdevice.infrastructure.protocol.DeviceProtocolAdapter.AttrReportData;
import com.iotplatform.virtualdevice.interfaces.dto.ThingModelDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 数据模拟引擎
 * 根据 ThingModel 和配置生成模拟数据
 */
@Slf4j
@Component
public class DataSimulator {

    /**
     * 生成批量属性数据
     */
    public List<AttrReportData> generateAttrData(VirtualDeviceInstance instance) {
        List<ThingModelDTO> thingModels = instance.getThingModels();
        if (thingModels == null || thingModels.isEmpty()) {
            log.warn("产品没有定义物模型, productId={}", instance.getProductId());
            return List.of();
        }

        List<AttrReportData> attrList = new ArrayList<>();
        long count = instance.getCounter().incrementAndGet();

        for (ThingModelDTO tm : thingModels) {
            Object value = generateValue(tm, instance.getStrategy(), count, instance.getConfigJson());
            AttrReportData attr = new AttrReportData(tm.getIdentifier(), value, "GOOD");
            attrList.add(attr);
        }

        return attrList;
    }

    /**
     * 根据物模型和数据类型生成值
     */
    private Object generateValue(ThingModelDTO tm, String strategy, long count, String configJson) {
        String dataType = tm.getDataType();
        double min = tm.getMin() != null ? tm.getMin() : 0;
        double max = tm.getMax() != null ? tm.getMax() : 100;

        double value;
        String upperStrategy = strategy != null ? strategy.toUpperCase() : "RANDOM";

        switch (upperStrategy) {
            case "FIXED":
                value = (min + max) / 2;
                break;
            case "SINE":
                value = (min + max) / 2 + ((max - min) / 2) * Math.sin(count * 0.1);
                break;
            case "STAIR":
                value = min + (count % ((long) (max - min) + 1));
                break;
            case "RANDOM":
            default:
                value = min + Math.random() * (max - min);
                break;
        }

        // 根据数据类型转换
        if ("int".equalsIgnoreCase(dataType)) {
            return (int) Math.round(value);
        } else if ("bool".equalsIgnoreCase(dataType)) {
            return value > ((min + max) / 2) ? true : false;
        } else if ("string".equalsIgnoreCase(dataType)) {
            return String.format("%.2f", value);
        } else {
            // float 或其他
            return Math.round(value * 100.0) / 100.0;
        }
    }
}