package com.iotplatform.device.application.service;

import com.iotplatform.device.domain.entity.DeviceGroup;
import com.iotplatform.device.domain.repository.DeviceGroupRepository;
import com.iotplatform.device.interfaces.dto.request.CreateDeviceGroupCommand;
import com.iotplatform.device.interfaces.dto.request.UpdateDeviceGroupCommand;
import com.iotplatform.device.interfaces.dto.response.DeviceGroupVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 设备分组服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DeviceGroupService {

    private final DeviceGroupRepository deviceGroupRepository;

    /**
     * 创建设备分组
     */
    @Transactional
    public DeviceGroupVO createGroup(CreateDeviceGroupCommand command) {
        log.info("创建设备分组, groupCode={}, groupName={}", command.getGroupCode(), command.getGroupName());

        deviceGroupRepository.findByGroupCode(command.getGroupCode())
                .ifPresent(g -> {
                    throw new RuntimeException("分组编码已存在");
                });

        DeviceGroup group = new DeviceGroup();
        BeanUtils.copyProperties(command, group);

        DeviceGroup saved = deviceGroupRepository.save(group);
        log.info("设备分组创建成功, groupId={}", saved.getId());
        return convertToVO(saved);
    }

    /**
     * 更新设备分组
     */
    @Transactional
    public DeviceGroupVO updateGroup(UpdateDeviceGroupCommand command) {
        log.info("更新设备分组, groupId={}", command.getId());

        DeviceGroup group = deviceGroupRepository.findById(command.getId())
                .orElseThrow(() -> new RuntimeException("分组不存在"));

        if (command.getGroupName() != null) {
            group.setGroupName(command.getGroupName());
        }
        if (command.getParentId() != null) {
            group.setParentId(command.getParentId());
        }
        if (command.getSortOrder() != null) {
            group.setSortOrder(command.getSortOrder());
        }
        if (command.getDescription() != null) {
            group.setDescription(command.getDescription());
        }

        DeviceGroup updated = deviceGroupRepository.update(group);
        log.info("设备分组更新成功, groupId={}", updated.getId());
        return convertToVO(updated);
    }

    /**
     * 获取分组详情
     */
    @Transactional(readOnly = true)
    public DeviceGroupVO getGroup(String id) {
        log.debug("获取分组详情, groupId={}", id);

        DeviceGroup group = deviceGroupRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("分组不存在"));
        return convertToVO(group);
    }

    /**
     * 删除设备分组
     */
    @Transactional
    public void deleteGroup(String id) {
        log.info("删除设备分组, groupId={}", id);

        deviceGroupRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("分组不存在"));
        deviceGroupRepository.deleteById(id);

        log.info("设备分组删除成功, groupId={}", id);
    }

    /**
     * 查询租户下所有分组
     */
    @Transactional(readOnly = true)
    public List<DeviceGroupVO> listByTenantId(Long tenantId) {
        log.debug("查询租户下所有分组, tenantId={}", tenantId);

        List<DeviceGroup> groups = deviceGroupRepository.findByTenantId(tenantId);
        return groups.stream().map(this::convertToVO).toList();
    }

    /**
     * 查询父分组下的子分组
     */
    @Transactional(readOnly = true)
    public List<DeviceGroupVO> listByParentId(String parentId) {
        log.debug("查询父分组下的子分组, parentId={}", parentId);

        List<DeviceGroup> groups = deviceGroupRepository.findByParentId(parentId);
        return groups.stream().map(this::convertToVO).toList();
    }

    private DeviceGroupVO convertToVO(DeviceGroup group) {
        DeviceGroupVO vo = new DeviceGroupVO();
        BeanUtils.copyProperties(group, vo);
        if (group.getCreatedTime() != null) {
            vo.setCreatedTime(group.getCreatedTime().toString());
        }
        return vo;
    }
}