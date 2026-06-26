package com.iotplatform.device.interfaces.controller;

import com.iotplatform.device.application.service.ThingModelService;
import com.iotplatform.device.interfaces.dto.response.ThingModelVO;
import com.iotplatform.framework.common.exception.BusinessException;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.util.StringUtils;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONWriter;
import com.alibaba.fastjson2.JSONReader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;

/**
 * 物模型导出控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/products/{productId}/thing-models")
@RequiredArgsConstructor
public class ThingModelExportController {

    private final ThingModelService thingModelService;

    /**
     * 导出物模型
     *
     * @param productId 产品ID
     * @param format    导出格式：json | excel | tsl
     * @param type      可选，按类型筛选：PROPERTY | SERVICE | EVENT
     * @param abbr      是否使用字段缩写（用于设备端内存优化，默认false）
     */
    @GetMapping("/export")
    public void exportThingModels(
            @PathVariable(value = "productId") String productId,
            @RequestParam(name = "format", defaultValue = "json") String format,
            @RequestParam(name = "type", required = false) String type,
            @RequestParam(name = "abbr", defaultValue = "false") boolean abbr,
            HttpServletResponse response) throws IOException {

        log.info("导出物模型, productId={}, format={}, type={}, abbr={}", productId, format, type, abbr);

        List<ThingModelVO> thingModels;
        if (StringUtils.hasText(type)) {
            thingModels = thingModelService.listByProductIdAndType(productId, type);
        } else {
            thingModels = thingModelService.listByProductId(productId);
        }

        if (thingModels == null || thingModels.isEmpty()) {
            throw new BusinessException("物模型列表为空，无法导出");
        }

        String filename = "thing-model-" + productId;

        switch (format.toLowerCase()) {
            case "json" -> exportJson(thingModels, response, filename, abbr);
            case "excel" -> exportExcel(thingModels, response, filename);
            case "tsl" -> exportTsl(thingModels, response, filename, productId, abbr);
            default -> throw new BusinessException("不支持的导出格式，仅支持：json、excel、tsl");
        }
    }

    /**
     * 导出为 JSON 格式
     *
     * @param abbr 是否使用字段缩写（设备端内存优化）
     */
    private void exportJson(List<ThingModelVO> thingModels, HttpServletResponse response, String filename, boolean abbr) throws IOException {
        Map<String, Object> result = buildThingModelStructure(thingModels, abbr);
        String json = JSON.toJSONString(result, JSONWriter.Feature.PrettyFormat);

        response.setContentType("application/json;charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"" + filename + ".json\"");
        response.getOutputStream().write(json.getBytes(StandardCharsets.UTF_8));
        response.getOutputStream().flush();
        log.info("JSON格式物模型导出成功, count={}, abbr={}", thingModels.size(), abbr);
    }

    /**
     * 导出为 Excel 格式 (CSV)
     */
    private void exportExcel(List<ThingModelVO> thingModels, HttpServletResponse response, String filename) throws IOException {
        StringBuilder csv = new StringBuilder();

        // CSV表头 - 按类型分组
        csv.append("类型,标识符,名称,数据类型,单位,最小值,最大值,步长,默认值,描述,枚举值,数据传输类型,上报策略,上报间隔,备注\n");

        // CSV数据行
        for (ThingModelVO tm : thingModels) {
            csv.append(escapeCsv(tm.getType())).append(",");
            csv.append(escapeCsv(tm.getIdentifier())).append(",");
            csv.append(escapeCsv(tm.getName())).append(",");
            csv.append(escapeCsv(tm.getDataType())).append(",");
            csv.append(escapeCsv(tm.getUnit())).append(",");
            csv.append(tm.getMin() != null ? tm.getMin() : "").append(",");
            csv.append(tm.getMax() != null ? tm.getMax() : "").append(",");
            csv.append(tm.getStep() != null ? tm.getStep() : "").append(",");
            csv.append(escapeCsv(tm.getDefaultValue())).append(",");
            csv.append(escapeCsv(tm.getDescription())).append(",");
            csv.append(escapeCsv(tm.getEnumValues())).append(",");
            csv.append(escapeCsv(tm.getDataTransferType())).append(",");
            csv.append(escapeCsv(tm.getReportStrategy())).append(",");
            csv.append(tm.getReportInterval() != null ? tm.getReportInterval() : "").append(",");
            csv.append(escapeCsv(tm.getRemark())).append("\n");
        }

        response.setContentType("text/csv;charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"" + filename + ".csv\"");
        response.getOutputStream().write(csv.toString().getBytes(StandardCharsets.UTF_8));
        response.getOutputStream().flush();
        log.info("Excel(CSV)格式物模型导出成功, count={}", thingModels.size());
    }

    /**
     * 导出为 TSL 格式
     *
     * @param abbr 是否使用字段缩写（设备端内存优化）
     */
    private void exportTsl(List<ThingModelVO> thingModels, HttpServletResponse response, String filename, String productId, boolean abbr) throws IOException {
        Map<String, Object> tsl = buildThingModelStructure(thingModels, abbr);
        // 覆盖 productId（从参数获取更准确）
        if (abbr) {
            tsl.put(ThingModelAbbrConstants.PRODUCT_ID, productId);
        } else {
            tsl.put("productId", productId);
        }

        String json = JSON.toJSONString(tsl, JSONWriter.Feature.PrettyFormat);

        response.setContentType("application/json;charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"" + filename + ".tsl\"");
        response.getOutputStream().write(json.getBytes(StandardCharsets.UTF_8));
        response.getOutputStream().flush();
        log.info("TSL格式物模型导出成功, count={}, abbr={}", thingModels.size(), abbr);
    }

    /**
     * 构建物模型结构（JSON导出使用相同结构）
     *
     * @param abbr 是否使用字段缩写（设备端内存优化）
     */
    private Map<String, Object> buildThingModelStructure(List<ThingModelVO> thingModels, boolean abbr) {
        // 使用LinkedHashMap保持字段顺序
        Map<String, Object> result = new LinkedHashMap<>();

        // 提取公共字段
        String productId = null;
        for (ThingModelVO tm : thingModels) {
            if (tm.getProductId() != null) {
                productId = tm.getProductId();
                break;
            }
        }

        // 公共字段
        if (abbr) {
            result.put(ThingModelAbbrConstants.PRODUCT_ID, productId);
            result.put(ThingModelAbbrConstants.VERSION, "1.0");
            result.put(ThingModelAbbrConstants.EXPORT_TIME, LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        } else {
            result.put("productId", productId);
            result.put("version", "1.0");
            result.put("exportTime", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        }

        // 按类型分组
        List<Map<String, Object>> properties = new java.util.ArrayList<>();
        List<Map<String, Object>> events = new java.util.ArrayList<>();
        List<Map<String, Object>> services = new java.util.ArrayList<>();

        for (ThingModelVO tm : thingModels) {
            Map<String, Object> item = buildThingModelItem(tm, abbr);

            String type = tm.getType();
            if ("PROPERTY".equals(type)) {
                properties.add(item);
            } else if ("EVENT".equals(type)) {
                if (Boolean.TRUE.equals(tm.getIsFault())) {
                    if (abbr) {
                        item.put(ThingModelAbbrConstants.IS_FAULT, true);
                    } else {
                        item.put("isFault", true);
                    }
                }
                events.add(item);
            } else if ("SERVICE".equals(type)) {
                services.add(item);
            }
        }

        // 构建类型结构对象
        Map<String, Object> propertyStruct = new LinkedHashMap<>();
        Map<String, Object> eventStruct = new LinkedHashMap<>();
        Map<String, Object> serviceStruct = new LinkedHashMap<>();

        if (abbr) {
            propertyStruct.put(ThingModelAbbrConstants.COUNT, properties.size());
            propertyStruct.put(ThingModelAbbrConstants.FIELDS, properties);
            eventStruct.put(ThingModelAbbrConstants.COUNT, events.size());
            eventStruct.put(ThingModelAbbrConstants.FIELDS, events);
            serviceStruct.put(ThingModelAbbrConstants.COUNT, services.size());
            serviceStruct.put(ThingModelAbbrConstants.FIELDS, services);
            result.put(ThingModelAbbrConstants.PROPERTY, propertyStruct);
            result.put(ThingModelAbbrConstants.EVENT, eventStruct);
            result.put(ThingModelAbbrConstants.SERVICE, serviceStruct);
        } else {
            propertyStruct.put("count", properties.size());
            propertyStruct.put("fields", properties);
            eventStruct.put("count", events.size());
            eventStruct.put("fields", events);
            serviceStruct.put("count", services.size());
            serviceStruct.put("fields", services);
            result.put("property", propertyStruct);
            result.put("event", eventStruct);
            result.put("service", serviceStruct);
        }

        return result;
    }

    /**
     * 构建单个物模型条目
     *
     * @param abbr 是否使用字段缩写（设备端内存优化）
     */
    private Map<String, Object> buildThingModelItem(ThingModelVO tm, boolean abbr) {
        // 使用LinkedHashMap保持字段顺序
        Map<String, Object> item = new LinkedHashMap<>();

        if (abbr) {
            // 缩写字段
            item.put(ThingModelAbbrConstants.IDENTIFIER, tm.getIdentifier());
            item.put(ThingModelAbbrConstants.NAME, tm.getName());
            item.put(ThingModelAbbrConstants.DATA_TYPE, tm.getDataType());
            if (tm.getUnit() != null) item.put(ThingModelAbbrConstants.UNIT, tm.getUnit());
            if (tm.getMin() != null) item.put(ThingModelAbbrConstants.MINIMUM, tm.getMin());
            if (tm.getMax() != null) item.put(ThingModelAbbrConstants.MAXIMUM, tm.getMax());
            if (tm.getStep() != null) item.put(ThingModelAbbrConstants.STEP, tm.getStep());
            if (tm.getDefaultValue() != null) item.put(ThingModelAbbrConstants.DEFAULT_VALUE, tm.getDefaultValue());
            if (tm.getDescription() != null) item.put(ThingModelAbbrConstants.DESCRIPTION, tm.getDescription());
            if (tm.getEnumValues() != null) item.put(ThingModelAbbrConstants.ENUM_VALUES, JSON.parseArray(tm.getEnumValues()));
            if (tm.getDataTransferType() != null) item.put(ThingModelAbbrConstants.DATA_TRANSFER_TYPE, tm.getDataTransferType());
            if (tm.getReportStrategy() != null) item.put(ThingModelAbbrConstants.REPORT_STRATEGY, tm.getReportStrategy());
            if (tm.getReportInterval() != null) item.put(ThingModelAbbrConstants.REPORT_INTERVAL, tm.getReportInterval());
            if (tm.getRemark() != null) item.put(ThingModelAbbrConstants.REMARK, tm.getRemark());
        } else {
            // 完整字段
            item.put("identifier", tm.getIdentifier());
            item.put("name", tm.getName());
            item.put("dataType", tm.getDataType());
            if (tm.getUnit() != null) item.put("unit", tm.getUnit());
            if (tm.getMin() != null) item.put("min", tm.getMin());
            if (tm.getMax() != null) item.put("max", tm.getMax());
            if (tm.getStep() != null) item.put("step", tm.getStep());
            if (tm.getDefaultValue() != null) item.put("defaultValue", tm.getDefaultValue());
            if (tm.getDescription() != null) item.put("description", tm.getDescription());
            if (tm.getEnumValues() != null) item.put("enumValues", JSON.parseArray(tm.getEnumValues()));
            if (tm.getDataTransferType() != null) item.put("dataTransferType", tm.getDataTransferType());
            if (tm.getReportStrategy() != null) item.put("reportStrategy", tm.getReportStrategy());
            if (tm.getReportInterval() != null) item.put("reportInterval", tm.getReportInterval());
            if (tm.getRemark() != null) item.put("remark", tm.getRemark());
        }
        return item;
    }

    /**
     * CSV内容转义
     */
    private String escapeCsv(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
