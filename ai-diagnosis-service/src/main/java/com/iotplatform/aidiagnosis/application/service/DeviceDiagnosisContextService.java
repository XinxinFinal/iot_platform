package com.iotplatform.aidiagnosis.application.service;

import com.iotplatform.aidiagnosis.domain.entity.DiagnosisToolLog;
import com.iotplatform.aidiagnosis.domain.repository.DiagnosisToolLogRepository;
import com.iotplatform.aidiagnosis.infrastructure.feign.DataCollectionClient;
import com.iotplatform.aidiagnosis.infrastructure.feign.DeviceMetaClient;
import com.iotplatform.aidiagnosis.infrastructure.feign.dto.DeviceDataResponse;
import com.iotplatform.aidiagnosis.infrastructure.feign.dto.DeviceEventDTO;
import com.iotplatform.aidiagnosis.infrastructure.feign.dto.DeviceVO;
import com.iotplatform.aidiagnosis.infrastructure.feign.dto.PageResultDTO;
import com.iotplatform.aidiagnosis.infrastructure.feign.dto.ThingModelVO;
import com.iotplatform.framework.common.result.Result;
import com.iotplatform.framework.common.util.JsonUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 设备实时上下文编排服务
 *
 * @author IoT Platform
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DeviceDiagnosisContextService {

    private final DeviceMetaClient deviceMetaClient;
    private final DataCollectionClient dataCollectionClient;
    private final DiagnosisToolLogRepository toolLogRepository;

    public DeviceDiagnosisContext buildContext(Long sessionId, String deviceKey, Long tenantId) {
        if (!StringUtils.hasText(deviceKey)) {
            return DeviceDiagnosisContext.builder()
                    .inputKey(deviceKey)
                    .thingModels(Collections.emptyList())
                    .latestData(Collections.emptyList())
                    .latestEvents(Collections.emptyList())
                    .build();
        }

        DeviceVO device = resolveDevice(sessionId, deviceKey, tenantId);
        if (device == null) {
            return DeviceDiagnosisContext.builder()
                    .inputKey(deviceKey)
                    .thingModels(Collections.emptyList())
                    .latestData(Collections.emptyList())
                    .latestEvents(Collections.emptyList())
                    .build();
        }
        List<ThingModelVO> thingModels = queryThingModels(sessionId, device, tenantId);
        List<DeviceDataResponse> data = queryLatestData(sessionId, device.getId(), tenantId);
        List<DeviceEventDTO> events = queryLatestEvents(sessionId, device.getId(), tenantId);

        return DeviceDiagnosisContext.builder()
                .inputKey(deviceKey)
                .device(device)
                .thingModels(thingModels)
                .latestData(data)
                .latestEvents(events)
                .build();
    }

    private DeviceVO resolveDevice(Long sessionId, String deviceKey, Long tenantId) {
        Result<DeviceVO> byId = safeCall("device.getById", sessionId, Map.of("deviceKey", deviceKey),
                () -> deviceMetaClient.getDevice(deviceKey), tenantId);
        if (isSuccessWithData(byId)) {
            return byId.getData();
        }

        Result<DeviceVO> byCode = safeCall("device.getByCode", sessionId, Map.of("deviceCode", deviceKey),
                () -> deviceMetaClient.getDeviceByCode(deviceKey), tenantId);
        if (isSuccessWithData(byCode)) {
            return byCode.getData();
        }

        log.warn("未解析到设备上下文，deviceKey={}", deviceKey);
        return null;
    }

    private List<ThingModelVO> queryThingModels(Long sessionId, DeviceVO device, Long tenantId) {
        if (device == null || !StringUtils.hasText(device.getProductId())) {
            return Collections.emptyList();
        }
        Result<List<ThingModelVO>> result = safeCall("device.listThingModels", sessionId,
                Map.of("productId", device.getProductId(), "type", "PROPERTY"),
                () -> deviceMetaClient.listThingModels(device.getProductId(), "PROPERTY"), tenantId);
        return isSuccessWithData(result) ? result.getData() : Collections.emptyList();
    }

    private List<DeviceDataResponse> queryLatestData(Long sessionId, String deviceId, Long tenantId) {
        if (!StringUtils.hasText(deviceId)) {
            return Collections.emptyList();
        }
        LocalDateTime end = LocalDateTime.now();
        LocalDateTime start = end.minusHours(24);
        Result<PageResultDTO<DeviceDataResponse>> result = safeCall("data.latest", sessionId,
                Map.of("deviceId", deviceId, "start", start.toString(), "end", end.toString()),
                () -> dataCollectionClient.queryDeviceData(deviceId, start, end), tenantId);
        if (!isSuccessWithData(result) || result.getData() == null || CollectionUtils.isEmpty(result.getData().getRecords())) {
            return Collections.emptyList();
        }
        return result.getData().getRecords().stream().limit(20).toList();
    }

    private List<DeviceEventDTO> queryLatestEvents(Long sessionId, String deviceId, Long tenantId) {
        if (!StringUtils.hasText(deviceId)) {
            return Collections.emptyList();
        }
        LocalDateTime end = LocalDateTime.now();
        LocalDateTime start = end.minusHours(24);
        Result<List<DeviceEventDTO>> result = safeCall("data.events", sessionId,
                Map.of("deviceId", deviceId, "start", start.toString(), "end", end.toString()),
                () -> dataCollectionClient.queryDeviceEvents(deviceId, start, end, null), tenantId);
        if (!isSuccessWithData(result) || CollectionUtils.isEmpty(result.getData())) {
            return Collections.emptyList();
        }
        return result.getData().stream().limit(20).toList();
    }

    private boolean isSuccessWithData(Result<?> result) {
        return result != null && result.getCode() == 200 && result.getData() != null;
    }

    private <T> Result<T> safeCall(String toolName, Long sessionId, Object request, RemoteCall<T> call, Long tenantId) {
        DiagnosisToolLog logEntity = new DiagnosisToolLog();
        logEntity.setSessionId(sessionId);
        logEntity.setToolName(toolName);
        logEntity.setRequestBody(JsonUtils.toJson(request));
        logEntity.setTenantId(tenantId == null ? 1L : tenantId);
        try {
            Result<T> result = call.call();
            logEntity.setStatus(result != null && result.getCode() == 200 ? "SUCCESS" : "FAILED");
            logEntity.setResponseBody(JsonUtils.toJson(result));
            toolLogRepository.save(logEntity);
            return result;
        } catch (Exception e) {
            logEntity.setStatus("FAILED");
            logEntity.setErrorMessage(e.getMessage());
            toolLogRepository.save(logEntity);
            log.warn("诊断工具调用失败: tool={}, error={}", toolName, e.getMessage());
            return null;
        }
    }

    private interface RemoteCall<T> {
        Result<T> call();
    }
}
