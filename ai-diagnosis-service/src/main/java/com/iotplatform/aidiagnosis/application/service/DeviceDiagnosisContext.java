package com.iotplatform.aidiagnosis.application.service;

import com.iotplatform.aidiagnosis.infrastructure.feign.dto.DeviceDataResponse;
import com.iotplatform.aidiagnosis.infrastructure.feign.dto.DeviceEventDTO;
import com.iotplatform.aidiagnosis.infrastructure.feign.dto.DeviceVO;
import com.iotplatform.aidiagnosis.infrastructure.feign.dto.ThingModelVO;
import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * 设备诊断上下文
 *
 * @author IoT Platform
 */
@Data
@Builder
public class DeviceDiagnosisContext {

    private String inputKey;
    private DeviceVO device;
    private List<ThingModelVO> thingModels;
    private List<DeviceDataResponse> latestData;
    private List<DeviceEventDTO> latestEvents;
}
