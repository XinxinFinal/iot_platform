//package com.iotplatform.device.application.service;
//
//import cn.hutool.core.codec.Base64;
//import com.iotplatform.device.domain.entity.Device;
//import com.iotplatform.device.domain.repository.DeviceRepository;
//import com.iotplatform.device.interfaces.dto.request.CreateDeviceCommand;
//import com.iotplatform.device.interfaces.dto.request.DeviceQuery;
//import com.iotplatform.device.interfaces.dto.request.UpdateDeviceCommand;
//import com.iotplatform.device.interfaces.dto.response.DeviceVO;
//import com.iotplatform.framework.common.result.PageResult;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.DisplayName;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//import org.springframework.test.util.ReflectionTestUtils;
//
//import javax.crypto.spec.SecretKeySpec;
//import java.nio.charset.StandardCharsets;
//import java.time.LocalDateTime;
//import java.util.Arrays;
//import java.util.List;
//import java.util.Optional;
//
//import static com.iotplatform.device.application.service.DeviceKeyGenerator.hkdf;
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.ArgumentMatchers.*;
//import static org.mockito.Mockito.*;
//
///**
// * DeviceService 单元测试
// */
//@ExtendWith(MockitoExtension.class)
//class DeviceServiceTest {
//
//    @Mock
//    private DeviceRepository deviceRepository;
//
//    @InjectMocks
//    private DeviceService deviceService;
//
//    private Device testDevice;
//
//    @BeforeEach
//    void setUp() {
//        testDevice = new Device();
//        testDevice.setId("device-1001");
//        testDevice.setDeviceCode("DEVICE001");
//        testDevice.setDeviceName("测试设备");
//        testDevice.setDeviceType("SENSOR");
//        testDevice.setProductId("product-001");
//        testDevice.setTenantId(1L);
//        testDevice.setStatus("INACTIVE");
//        testDevice.setDescription("测试设备描述");
//        testDevice.setCreatedTime(LocalDateTime.now());
//    }
//
//    /**
//     * TC-DEVICE-01: 创建设备 - 正常创建
//     */
//    @Test
//    @DisplayName("TC-DEVICE-01: 创建设备成功")
//    void testCreateDeviceSuccess() {
//        // 准备数据
//        CreateDeviceCommand command = new CreateDeviceCommand();
//        command.setDeviceCode("NEW001");
//        command.setDeviceName("新建设备");
//        command.setDeviceType("ACTUATOR");
//        command.setProductId("product-002");
//        command.setTenantId(1L);
//
//        when(deviceRepository.findByDeviceCode("NEW001")).thenReturn(Optional.empty());
//        when(deviceRepository.save(any(Device.class))).thenAnswer(invocation -> {
//            Device device = invocation.getArgument(0);
//            device.setId("device-new");
//            return device;
//        });
//
//        // 执行
//        DeviceVO result = deviceService.createDevice(command);
//
//        // 验证
//        assertNotNull(result);
//        assertEquals("NEW001", result.getDeviceCode());
//        assertEquals("新建设备", result.getDeviceName());
//        assertEquals("INACTIVE", result.getStatus());
//        verify(deviceRepository).save(any(Device.class));
//    }
//
//    /**
//     * TC-DEVICE-02: 创建设备 - 设备编码重复
//     */
//    @Test
//    @DisplayName("TC-DEVICE-02: 创建设备失败-设备编码已存在")
//    void testCreateDeviceDuplicateCode() {
//        // 准备数据
//        CreateDeviceCommand command = new CreateDeviceCommand();
//        command.setDeviceCode("DEVICE001");
//        command.setDeviceName("新建设备");
//
//        when(deviceRepository.findByDeviceCode("DEVICE001")).thenReturn(Optional.of(testDevice));
//
//        // 执行 & 验证
//        RuntimeException exception = assertThrows(RuntimeException.class,
//                () -> deviceService.createDevice(command));
//
//        assertEquals("设备编码已存在", exception.getMessage());
//        verify(deviceRepository, never()).save(any());
//    }
//
//    /**
//     * TC-DEVICE-03: 更新设备 - 正常更新
//     */
//    @Test
//    @DisplayName("TC-DEVICE-03: 更新设备成功")
//    void testUpdateDeviceSuccess() {
//        // 准备数据
//        UpdateDeviceCommand command = new UpdateDeviceCommand();
//        command.setId("device-1001");
//        command.setDeviceName("更新后的设备名称");
//        command.setDescription("更新后的描述");
//
//        when(deviceRepository.findById("device-1001")).thenReturn(Optional.of(testDevice));
//        when(deviceRepository.update(any(Device.class))).thenReturn(testDevice);
//
//        // 执行
//        DeviceVO result = deviceService.updateDevice(command);
//
//        // 验证
//        assertNotNull(result);
//        assertEquals("更新后的设备名称", testDevice.getDeviceName());
//        verify(deviceRepository).update(any(Device.class));
//    }
//
//    /**
//     * TC-DEVICE-03: 更新设备 - 设备不存在
//     */
//    @Test
//    @DisplayName("TC-DEVICE-03: 更新设备失败-设备不存在")
//    void testUpdateDeviceNotFound() {
//        // 准备数据
//        UpdateDeviceCommand command = new UpdateDeviceCommand();
//        command.setId("nonexistent-device");
//        command.setDeviceName("新名称");
//
//        when(deviceRepository.findById("nonexistent-device")).thenReturn(Optional.empty());
//
//        // 执行 & 验证
//        RuntimeException exception = assertThrows(RuntimeException.class,
//                () -> deviceService.updateDevice(command));
//
//        assertEquals("设备不存在", exception.getMessage());
//    }
//
//    /**
//     * TC-DEVICE-04: 获取设备详情
//     */
//    @Test
//    @DisplayName("TC-DEVICE-04: 获取设备详情成功")
//    void testGetDeviceSuccess() {
//        // 准备数据
//        when(deviceRepository.findById("device-1001")).thenReturn(Optional.of(testDevice));
//
//        // 执行
//        DeviceVO result = deviceService.getDevice("device-1001");
//
//        // 验证
//        assertNotNull(result);
//        assertEquals("DEVICE001", result.getDeviceCode());
//        assertEquals("测试设备", result.getDeviceName());
//    }
//
//    /**
//     * TC-DEVICE-04: 获取设备详情 - 设备不存在
//     */
//    @Test
//    @DisplayName("TC-DEVICE-04: 获取设备详情失败-设备不存在")
//    void testGetDeviceNotFound() {
//        // 准备数据
//        when(deviceRepository.findById("nonexistent")).thenReturn(Optional.empty());
//
//        // 执行 & 验证
//        RuntimeException exception = assertThrows(RuntimeException.class,
//                () -> deviceService.getDevice("nonexistent"));
//
//        assertEquals("设备不存在", exception.getMessage());
//    }
//
//    /**
//     * TC-DEVICE-05: 删除设备
//     */
//    @Test
//    @DisplayName("TC-DEVICE-05: 删除设备成功")
//    void testDeleteDeviceSuccess() {
//        // 准备数据
//        when(deviceRepository.findById("device-1001")).thenReturn(Optional.of(testDevice));
//        doNothing().when(deviceRepository).deleteById("device-1001");
//
//        // 执行
//        deviceService.deleteDevice("device-1001");
//
//        // 验证
//        verify(deviceRepository).deleteById("device-1001");
//    }
//
//    /**
//     * TC-DEVICE-05: 删除设备 - 设备不存在
//     */
//    @Test
//    @DisplayName("TC-DEVICE-05: 删除设备失败-设备不存在")
//    void testDeleteDeviceNotFound() {
//        // 准备数据
//        when(deviceRepository.findById("nonexistent")).thenReturn(Optional.empty());
//
//        // 执行 & 验证
//        RuntimeException exception = assertThrows(RuntimeException.class,
//                () -> deviceService.deleteDevice("nonexistent"));
//
//        verify(deviceRepository, never()).deleteById(anyString());
//    }
//
//    /**
//     * TC-DEVICE-06: 查询设备列表（分页）
//     */
//    @Test
//    @DisplayName("TC-DEVICE-06: 查询设备列表成功")
//    void testQueryDevicesSuccess() {
//        // 准备数据
//        DeviceQuery query = new DeviceQuery();
//        query.setTenantId(1L);
//        query.setCurrent(1);
//        query.setSize(10);
//
//        List<Device> devices = Arrays.asList(testDevice);
//        when(deviceRepository.findByTenantId(1L)).thenReturn(devices);
//
//        // 执行
//        PageResult<DeviceVO> result = deviceService.queryDevices(query);
//
//        // 验证
//        assertNotNull(result);
//        assertEquals(1, result.getRecords().size());
//        assertEquals("DEVICE001", result.getRecords().get(0).getDeviceCode());
//    }
//
//    /**
//     * TC-DEVICE-07: 根据设备编码获取设备
//     */
//    @Test
//    @DisplayName("TC-DEVICE-07: 根据设备编码获取设备成功")
//    void testGetDeviceByCodeSuccess() {
//        // 准备数据
//        when(deviceRepository.findByDeviceCode("DEVICE001")).thenReturn(Optional.of(testDevice));
//
//        // 执行
//        DeviceVO result = deviceService.getDeviceByCode("DEVICE001");
//
//        // 验证
//        assertNotNull(result);
//        assertEquals("DEVICE001", result.getDeviceCode());
//    }
//
//    /**
//     * TC-DEVICE-07: 根据设备编码获取设备 - 不存在
//     */
//    @Test
//    @DisplayName("TC-DEVICE-07: 根据设备编码获取设备失败-设备不存在")
//    void testGetDeviceByCodeNotFound() {
//        // 准备数据
//        when(deviceRepository.findByDeviceCode("NONEXISTENT")).thenReturn(Optional.empty());
//
//        // 执行 & 验证
//        RuntimeException exception = assertThrows(RuntimeException.class,
//                () -> deviceService.getDeviceByCode("NONEXISTENT"));
//
//        assertEquals("设备不存在", exception.getMessage());
//    }
//
//    /**
//     * TC-DEVICE-08: 更新设备状态
//     */
//    @Test
//    @DisplayName("TC-DEVICE-08: 更新设备状态成功")
//    void testUpdateDeviceStatusSuccess() {
//        // 准备数据
//        when(deviceRepository.findById("device-1001")).thenReturn(Optional.of(testDevice));
//        when(deviceRepository.update(any(Device.class))).thenReturn(testDevice);
//
//        // 执行
//        deviceService.updateDeviceStatus("device-1001", "ONLINE");
//
//        // 验证
//        assertEquals("ONLINE", testDevice.getStatus());
//        verify(deviceRepository).update(testDevice);
//    }
//
//    /**
//     * TC-DEVICE-08: 更新设备状态 - 设备不存在
//     */
//    @Test
//    @DisplayName("TC-DEVICE-08: 更新设备状态失败-设备不存在")
//    void testUpdateDeviceStatusNotFound() {
//        // 准备数据
//        when(deviceRepository.findById("nonexistent")).thenReturn(Optional.empty());
//
//        // 执行 & 验证
//        RuntimeException exception = assertThrows(RuntimeException.class,
//                () -> deviceService.updateDeviceStatus("nonexistent", "ONLINE"));
//
//        verify(deviceRepository, never()).update(any());
//    }
//}