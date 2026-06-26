package com.iotplatform.datacollection.application.service;

import com.iotplatform.datacollection.domain.entity.DeviceData;
import com.iotplatform.datacollection.domain.repository.DeviceDataRepository;
import com.iotplatform.datacollection.infrastructure.timeseries.TimeSeriesDatabaseFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * DataCollectionService 单元测试
 */
@ExtendWith(MockitoExtension.class)
class DataCollectionServiceTest {

    @Mock
    private DeviceDataRepository deviceDataRepository;

    @Mock
    private TimeSeriesDatabaseFactory timeSeriesDatabaseFactory;

    private DataCollectionService dataCollectionService;

    @BeforeEach
    void setUp() {
        dataCollectionService = new DataCollectionService(deviceDataRepository, timeSeriesDatabaseFactory);
    }

    /**
     * 测试上报单条设备数据
     */
    @Test
    @DisplayName("上传单条设备数据成功")
    void testUploadDataSuccess() {
        // 准备数据
        DeviceData data = new DeviceData();
        data.setDeviceId("device-001");
        data.setDeviceCode("DEVICE001");
        data.setDataType("temperature");
        data.setDataValue("25.5");
        data.setUnit("℃");

        // 执行
        dataCollectionService.uploadData(data);

        // 验证
        assertNotNull(data.getId());
        assertNotNull(data.getCreateTime());
        verify(deviceDataRepository).save(data);
    }

    /**
     * 测试批量上报设备数据
     */
    @Test
    @DisplayName("批量上传设备数据成功")
    void testBatchUploadDataSuccess() {
        // 准备数据
        DeviceData data1 = new DeviceData();
        data1.setDeviceId("device-001");
        data1.setDataType("temperature");
        data1.setDataValue("25.5");

        DeviceData data2 = new DeviceData();
        data2.setDeviceId("device-002");
        data2.setDataType("humidity");
        data2.setDataValue("60");

        List<DeviceData> dataList = Arrays.asList(data1, data2);

        // 执行
        dataCollectionService.batchUploadData(dataList);

        // 验证
        verify(deviceDataRepository).batchSave(dataList);
    }

    /**
     * 测试批量上报空数据
     */
    @Test
    @DisplayName("批量上传空数据列表")
    void testBatchUploadDataEmpty() {
        // 执行
        dataCollectionService.batchUploadData(null);
        dataCollectionService.batchUploadData(Arrays.asList());

        // 验证 - 不应该调用 save
        verify(deviceDataRepository, never()).save(any());
        verify(deviceDataRepository, never()).batchSave(any());
    }

    /**
     * 测试查询设备历史数据
     */
    @Test
    @DisplayName("查询设备历史数据成功")
    void testQueryDeviceDataSuccess() {
        // 准备数据
        String deviceId = "device-001";
        LocalDateTime start = LocalDateTime.now().minusDays(1);
        LocalDateTime end = LocalDateTime.now();

        DeviceData data1 = new DeviceData();
        data1.setId("data-001");
        data1.setDeviceId(deviceId);
        data1.setDataType("temperature");
        data1.setDataValue("25.5");

        when(deviceDataRepository.queryByDeviceId(deviceId, start, end))
                .thenReturn(Arrays.asList(data1));

        // 执行
        List<DeviceData> result = dataCollectionService.queryDeviceData(deviceId, start, end);

        // 验证
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("25.5", result.get(0).getDataValue());
        verify(deviceDataRepository).queryByDeviceId(deviceId, start, end);
    }

    /**
     * 测试ID为空时自动生成
     */
    @Test
    @DisplayName("上传数据时ID为空自动生成")
    void testUploadDataWithNullId() {
        // 准备数据
        DeviceData data = new DeviceData();
        data.setDeviceId("device-001");
        data.setDataType("temperature");
        data.setDataValue("25.5");

        // 执行
        dataCollectionService.uploadData(data);

        // 验证
        assertNotNull(data.getId());
        verify(deviceDataRepository).save(data);
    }
}