package com.iotplatform.datacollection.interfaces.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

/**
 * 设备数据批量上传请求DTO
 *
 * @author IoT Platform
 * @date 2026-05-10
 */
@Data
public class DeviceDataBatchRequest {

    /**
     * 数据列表
     */
    @NotEmpty(message = "数据列表不能为空")
    @Valid
    private List<DeviceDataRequest> dataList;
}