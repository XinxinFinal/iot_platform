package com.iotplatform.device.interfaces.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.iotplatform.device.application.service.DeviceService;
import com.iotplatform.device.interfaces.dto.request.CreateDeviceCommand;
import com.iotplatform.device.interfaces.dto.request.DeviceQuery;
import com.iotplatform.device.interfaces.dto.request.UpdateDeviceCommand;
import com.iotplatform.device.interfaces.dto.response.DeviceVO;
import com.iotplatform.framework.common.exception.GlobalExceptionHandler;
import com.iotplatform.framework.common.result.PageResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Arrays;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * DeviceController 单元测试（不使用Spring上下文）
 */
@ExtendWith(MockitoExtension.class)
class DeviceControllerTest {

    private MockMvc mockMvc;

    @Mock
    private DeviceService deviceService;

    @InjectMocks
    private DeviceController deviceController;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(deviceController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
        objectMapper = new ObjectMapper();
    }

    private DeviceVO createTestDeviceVO() {
        DeviceVO vo = new DeviceVO();
        vo.setId("device-1001");
        vo.setDeviceCode("DEVICE001");
        vo.setDeviceName("测试设备");
        vo.setDeviceType("SENSOR");
        vo.setStatus("INACTIVE");
        return vo;
    }

    /**
     * TC-DCTRL-01: POST /devices - 正常创建
     */
    @Test
    @DisplayName("TC-DCTRL-01: 创建设备成功")
    void testCreateDeviceSuccess() throws Exception {
        // 准备数据
        CreateDeviceCommand command = new CreateDeviceCommand();
        command.setDeviceCode("NEW001");
        command.setDeviceName("新建设备");
        command.setDeviceType("SENSOR");
        command.setProductId("product-001");
        command.setTenantId(1L);

        DeviceVO deviceVO = new DeviceVO();
        deviceVO.setId("device-new");
        deviceVO.setDeviceCode("NEW001");
        deviceVO.setDeviceName("新建设备");
        deviceVO.setDeviceType("SENSOR");
        deviceVO.setProductId("product-001");
        deviceVO.setStatus("INACTIVE");

        when(deviceService.createDevice(any(CreateDeviceCommand.class))).thenReturn(deviceVO);

        // 执行 & 验证
        mockMvc.perform(post("/devices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(command)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.deviceCode").value("NEW001"))
                .andExpect(jsonPath("$.data.deviceName").value("新建设备"));
    }

    /**
     * TC-DCTRL-02: GET /devices/{id} - 设备存在
     */
    @Test
    @DisplayName("TC-DCTRL-02: 获取设备详情成功")
    void testGetDeviceSuccess() throws Exception {
        // 准备数据
        DeviceVO deviceVO = createTestDeviceVO();
        when(deviceService.getDevice("device-1001")).thenReturn(deviceVO);

        // 执行 & 验证
        mockMvc.perform(get("/devices/device-1001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.deviceCode").value("DEVICE001"));
    }

    /**
     * TC-DCTRL-02: GET /devices/{id} - 设备不存在
     */
    @Test
    @DisplayName("TC-DCTRL-02: 获取设备详情失败-设备不存在")
    void testGetDeviceNotFound() throws Exception {
        // 准备数据
        when(deviceService.getDevice("nonexistent")).thenThrow(new RuntimeException("设备不存在"));

        // 执行 & 验证
        mockMvc.perform(get("/devices/nonexistent"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500));
    }

    /**
     * TC-DCTRL-03: PUT /devices/{id} - 正常更新
     */
    @Test
    @DisplayName("TC-DCTRL-03: 更新设备成功")
    void testUpdateDeviceSuccess() throws Exception {
        // 准备数据
        UpdateDeviceCommand command = new UpdateDeviceCommand();
        command.setDeviceName("更新后的设备名称");
        command.setDescription("更新后的描述");

        DeviceVO deviceVO = new DeviceVO();
        deviceVO.setId("device-1001");
        deviceVO.setDeviceCode("DEVICE001");
        deviceVO.setDeviceName("更新后的设备名称");
        deviceVO.setDescription("更新后的描述");

        when(deviceService.updateDevice(any(UpdateDeviceCommand.class))).thenReturn(deviceVO);

        // 执行 & 验证
        mockMvc.perform(put("/devices/device-1001")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(command)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.deviceName").value("更新后的设备名称"));
    }

    /**
     * TC-DCTRL-04: DELETE /devices/{id} - 正常删除
     */
    @Test
    @DisplayName("TC-DCTRL-04: 删除设备成功")
    void testDeleteDeviceSuccess() throws Exception {
        // 准备数据
        doNothing().when(deviceService).deleteDevice("device-1001");

        // 执行 & 验证
        mockMvc.perform(delete("/devices/device-1001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(deviceService).deleteDevice("device-1001");
    }

    /**
     * TC-DCTRL-05: GET /devices - 分页查询
     */
    @Test
    @DisplayName("TC-DCTRL-05: 查询设备列表成功")
    void testQueryDevicesSuccess() throws Exception {
        // 准备数据
        DeviceVO deviceVO = new DeviceVO();
        deviceVO.setId("device-1001");
        deviceVO.setDeviceCode("DEVICE001");
        deviceVO.setDeviceName("测试设备");
        deviceVO.setStatus("INACTIVE");

        PageResult<DeviceVO> pageResult = PageResult.of(
                Arrays.asList(deviceVO),
                1,
                1,
                10
        );

        when(deviceService.queryDevices(any(DeviceQuery.class))).thenReturn(pageResult);

        // 执行 & 验证
        mockMvc.perform(get("/devices")
                        .param("tenantId", "1")
                        .param("current", "1")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.records[0].deviceCode").value("DEVICE001"));
    }

    /**
     * GET /devices/code/{deviceCode} - 根据设备编码获取设备
     */
    @Test
    @DisplayName("根据设备编码获取设备成功")
    void testGetDeviceByCodeSuccess() throws Exception {
        // 准备数据
        DeviceVO deviceVO = new DeviceVO();
        deviceVO.setId("device-1001");
        deviceVO.setDeviceCode("DEVICE001");
        deviceVO.setDeviceName("测试设备");
        deviceVO.setStatus("ONLINE");

        when(deviceService.getDeviceByCode("DEVICE001")).thenReturn(deviceVO);

        // 执行 & 验证
        mockMvc.perform(get("/devices/code/DEVICE001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.deviceCode").value("DEVICE001"))
                .andExpect(jsonPath("$.data.status").value("ONLINE"));
    }

    /**
     * PUT /devices/{id}/status - 更新设备状态
     */
    @Test
    @DisplayName("更新设备状态成功")
    void testUpdateDeviceStatusSuccess() throws Exception {
        // 准备数据
        doNothing().when(deviceService).updateDeviceStatus("device-1001", "ONLINE");

        // 执行 & 验证
        mockMvc.perform(put("/devices/device-1001/status")
                        .param("status", "ONLINE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(deviceService).updateDeviceStatus("device-1001", "ONLINE");
    }
}