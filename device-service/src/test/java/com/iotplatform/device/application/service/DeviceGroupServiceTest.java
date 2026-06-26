package com.iotplatform.device.application.service;

import com.iotplatform.device.domain.entity.DeviceGroup;
import com.iotplatform.device.domain.repository.DeviceGroupRepository;
import com.iotplatform.device.interfaces.dto.request.CreateDeviceGroupCommand;
import com.iotplatform.device.interfaces.dto.request.UpdateDeviceGroupCommand;
import com.iotplatform.device.interfaces.dto.response.DeviceGroupVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * DeviceGroupService 单元测试
 */
@ExtendWith(MockitoExtension.class)
class DeviceGroupServiceTest {

    @Mock
    private DeviceGroupRepository deviceGroupRepository;

    @InjectMocks
    private DeviceGroupService deviceGroupService;

    private DeviceGroup rootGroup;
    private DeviceGroup childGroup;

    @BeforeEach
    void setUp() {
        rootGroup = new DeviceGroup();
        rootGroup.setId("group-1");
        rootGroup.setGroupCode("DEFAULT");
        rootGroup.setGroupName("默认分组");
        rootGroup.setParentId(null);
        rootGroup.setTenantId(1L);
        rootGroup.setSortOrder(1);
        rootGroup.setDescription("默认分组描述");
        rootGroup.setCreatedTime(LocalDateTime.now());

        childGroup = new DeviceGroup();
        childGroup.setId("group-1-1");
        childGroup.setGroupCode("SUB_DEFAULT");
        childGroup.setGroupName("子分组");
        childGroup.setParentId("group-1");
        childGroup.setTenantId(1L);
        childGroup.setSortOrder(1);
        childGroup.setDescription("子分组描述");
        childGroup.setCreatedTime(LocalDateTime.now());
    }

    /**
     * TC-GROUP-01: 创建设备分组 - 正常创建
     */
    @Test
    @DisplayName("TC-GROUP-01: 创建设备分组成功")
    void testCreateGroupSuccess() {
        // 准备数据
        CreateDeviceGroupCommand command = new CreateDeviceGroupCommand();
        command.setGroupCode("NEW_GROUP");
        command.setGroupName("新建分组");
        command.setTenantId(1L);
        command.setSortOrder(1);
        command.setDescription("新建分组描述");

        when(deviceGroupRepository.findByGroupCode("NEW_GROUP")).thenReturn(Optional.empty());
        when(deviceGroupRepository.save(any(DeviceGroup.class))).thenAnswer(invocation -> {
            DeviceGroup group = invocation.getArgument(0);
            group.setId("group-new");
            return group;
        });

        // 执行
        DeviceGroupVO result = deviceGroupService.createGroup(command);

        // 验证
        assertNotNull(result);
        assertEquals("NEW_GROUP", result.getGroupCode());
        assertEquals("新建分组", result.getGroupName());
        verify(deviceGroupRepository).save(any(DeviceGroup.class));
    }

    /**
     * TC-GROUP-02: 创建设备分组 - 编码重复
     */
    @Test
    @DisplayName("TC-GROUP-02: 创建设备分组失败-分组编码已存在")
    void testCreateGroupDuplicateCode() {
        // 准备数据
        CreateDeviceGroupCommand command = new CreateDeviceGroupCommand();
        command.setGroupCode("DEFAULT");
        command.setGroupName("新建分组");
        command.setTenantId(1L);

        when(deviceGroupRepository.findByGroupCode("DEFAULT")).thenReturn(Optional.of(rootGroup));

        // 执行 & 验证
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> deviceGroupService.createGroup(command));

        assertEquals("分组编码已存在", exception.getMessage());
        verify(deviceGroupRepository, never()).save(any());
    }

    /**
     * TC-GROUP-03: 更新设备分组 - 正常更新
     */
    @Test
    @DisplayName("TC-GROUP-03: 更新设备分组成功")
    void testUpdateGroupSuccess() {
        // 准备数据
        UpdateDeviceGroupCommand command = new UpdateDeviceGroupCommand();
        command.setId("group-1");
        command.setGroupName("更新后的分组名称");
        command.setDescription("更新后的描述");

        when(deviceGroupRepository.findById("group-1")).thenReturn(Optional.of(rootGroup));
        when(deviceGroupRepository.update(any(DeviceGroup.class))).thenReturn(rootGroup);

        // 执行
        DeviceGroupVO result = deviceGroupService.updateGroup(command);

        // 验证
        assertNotNull(result);
        assertEquals("更新后的分组名称", rootGroup.getGroupName());
        verify(deviceGroupRepository).update(any(DeviceGroup.class));
    }

    /**
     * TC-GROUP-03: 更新设备分组 - 分组不存在
     */
    @Test
    @DisplayName("TC-GROUP-03: 更新设备分组失败-分组不存在")
    void testUpdateGroupNotFound() {
        // 准备数据
        UpdateDeviceGroupCommand command = new UpdateDeviceGroupCommand();
        command.setId("nonexistent");
        command.setGroupName("新名称");

        when(deviceGroupRepository.findById("nonexistent")).thenReturn(Optional.empty());

        // 执行 & 验证
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> deviceGroupService.updateGroup(command));

        assertEquals("分组不存在", exception.getMessage());
        verify(deviceGroupRepository, never()).update(any());
    }

    /**
     * TC-GROUP-04: 获取设备分组详情
     */
    @Test
    @DisplayName("TC-GROUP-04: 获取设备分组详情成功")
    void testGetGroupSuccess() {
        // 准备数据
        when(deviceGroupRepository.findById("group-1")).thenReturn(Optional.of(rootGroup));

        // 执行
        DeviceGroupVO result = deviceGroupService.getGroup("group-1");

        // 验证
        assertNotNull(result);
        assertEquals("DEFAULT", result.getGroupCode());
        assertEquals("默认分组", result.getGroupName());
    }

    /**
     * TC-GROUP-05: 获取设备分组详情 - 分组不存在
     */
    @Test
    @DisplayName("TC-GROUP-05: 获取设备分组详情失败-分组不存在")
    void testGetGroupNotFound() {
        // 准备数据
        when(deviceGroupRepository.findById("nonexistent")).thenReturn(Optional.empty());

        // 执行 & 验证
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> deviceGroupService.getGroup("nonexistent"));

        assertEquals("分组不存在", exception.getMessage());
    }

    /**
     * TC-GROUP-06: 删除设备分组
     */
    @Test
    @DisplayName("TC-GROUP-06: 删除设备分组成功")
    void testDeleteGroupSuccess() {
        // 准备数据
        when(deviceGroupRepository.findById("group-1")).thenReturn(Optional.of(rootGroup));
        doNothing().when(deviceGroupRepository).deleteById("group-1");

        // 执行
        deviceGroupService.deleteGroup("group-1");

        // 验证
        verify(deviceGroupRepository).deleteById("group-1");
    }

    /**
     * TC-GROUP-06: 删除设备分组 - 分组不存在
     */
    @Test
    @DisplayName("TC-GROUP-06: 删除设备分组失败-分组不存在")
    void testDeleteGroupNotFound() {
        // 准备数据
        when(deviceGroupRepository.findById("nonexistent")).thenReturn(Optional.empty());

        // 执行 & 验证
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> deviceGroupService.deleteGroup("nonexistent"));

        assertEquals("分组不存在", exception.getMessage());
        verify(deviceGroupRepository, never()).deleteById(anyString());
    }

    /**
     * TC-GROUP-07: 查询租户下所有分组
     */
    @Test
    @DisplayName("TC-GROUP-07: 查询租户下所有分组成功")
    void testListByTenantIdSuccess() {
        // 准备数据
        when(deviceGroupRepository.findByTenantId(1L))
                .thenReturn(Arrays.asList(rootGroup, childGroup));

        // 执行
        List<DeviceGroupVO> result = deviceGroupService.listByTenantId(1L);

        // 验证
        assertNotNull(result);
        assertEquals(2, result.size());
    }

    /**
     * TC-GROUP-07: 查询租户下所有分组 - 空列表
     */
    @Test
    @DisplayName("TC-GROUP-07: 查询租户下所有分组-空列表")
    void testListByTenantIdEmpty() {
        // 准备数据
        when(deviceGroupRepository.findByTenantId(999L)).thenReturn(Collections.emptyList());

        // 执行
        List<DeviceGroupVO> result = deviceGroupService.listByTenantId(999L);

        // 验证
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    /**
     * TC-GROUP-08: 查询父分组下的子分组
     */
    @Test
    @DisplayName("TC-GROUP-08: 查询父分组下的子分组成功")
    void testListByParentIdSuccess() {
        // 准备数据
        when(deviceGroupRepository.findByParentId("group-1"))
                .thenReturn(Arrays.asList(childGroup));

        // 执行
        List<DeviceGroupVO> result = deviceGroupService.listByParentId("group-1");

        // 验证
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("SUB_DEFAULT", result.get(0).getGroupCode());
    }

    /**
     * TC-GROUP-08: 查询父分组下的子分组 - 无子分组
     */
    @Test
    @DisplayName("TC-GROUP-08: 查询父分组下的子分组-无子分组")
    void testListByParentIdEmpty() {
        // 准备数据
        when(deviceGroupRepository.findByParentId("group-1"))
                .thenReturn(Collections.emptyList());

        // 执行
        List<DeviceGroupVO> result = deviceGroupService.listByParentId("group-1");

        // 验证
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    /**
     * TC-GROUP-09: 更新设备分组 - 部分字段更新
     */
    @Test
    @DisplayName("TC-GROUP-09: 更新设备分组-仅更新名称")
    void testUpdateGroupPartialUpdate() {
        // 准备数据
        UpdateDeviceGroupCommand command = new UpdateDeviceGroupCommand();
        command.setId("group-1");
        command.setGroupName("仅更新名称");

        when(deviceGroupRepository.findById("group-1")).thenReturn(Optional.of(rootGroup));
        when(deviceGroupRepository.update(any(DeviceGroup.class))).thenAnswer(invocation -> {
            DeviceGroup group = invocation.getArgument(0);
            return group;
        });

        // 执行
        DeviceGroupVO result = deviceGroupService.updateGroup(command);

        // 验证
        assertNotNull(result);
        assertEquals("仅更新名称", rootGroup.getGroupName());
        assertEquals("默认分组描述", rootGroup.getDescription()); // 未更新
    }

    /**
     * TC-GROUP-10: 分组VO转换测试
     */
    @Test
    @DisplayName("TC-GROUP-10: 设备分组实体转换为VO")
    void testConvertToVO() {
        // 准备数据
        when(deviceGroupRepository.findById("group-1")).thenReturn(Optional.of(rootGroup));

        // 执行
        DeviceGroupVO result = deviceGroupService.getGroup("group-1");

        // 验证
        assertNotNull(result);
        assertEquals(rootGroup.getId(), result.getId());
        assertEquals(rootGroup.getGroupCode(), result.getGroupCode());
        assertEquals(rootGroup.getGroupName(), result.getGroupName());
        assertEquals(rootGroup.getParentId(), result.getParentId());
        assertEquals(rootGroup.getTenantId(), result.getTenantId());
        assertEquals(rootGroup.getSortOrder(), result.getSortOrder());
        assertEquals(rootGroup.getDescription(), result.getDescription());
    }
}