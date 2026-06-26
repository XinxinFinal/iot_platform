package com.iotplatform.device.interfaces.controller;

import com.iotplatform.device.application.service.DeviceGroupService;
import com.iotplatform.device.interfaces.dto.request.CreateDeviceGroupCommand;
import com.iotplatform.device.interfaces.dto.request.DeviceGroupQuery;
import com.iotplatform.device.interfaces.dto.request.UpdateDeviceGroupCommand;
import com.iotplatform.device.interfaces.dto.response.DeviceGroupVO;
import com.iotplatform.framework.common.result.Result;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 设备分组控制器
 */
@RestController
@RequestMapping("/device-groups")
@RequiredArgsConstructor
public class DeviceGroupController {

    private final DeviceGroupService deviceGroupService;

    /**
     * 创建设备分组
     */
    @PostMapping
    public Result<DeviceGroupVO> createGroup(@Valid @RequestBody CreateDeviceGroupCommand command) {
        DeviceGroupVO vo = deviceGroupService.createGroup(command);
        return Result.success(vo);
    }

    /**
     * 更新设备分组
     */
    @PutMapping("/{id}")
    public Result<DeviceGroupVO> updateGroup(@PathVariable("id") String id,
                                              @RequestBody UpdateDeviceGroupCommand command) {
        command.setId(id);
        DeviceGroupVO vo = deviceGroupService.updateGroup(command);
        return Result.success(vo);
    }

    /**
     * 获取分组详情
     */
    @GetMapping("/{id}")
    public Result<DeviceGroupVO> getGroup(@PathVariable("id") String id) {
        DeviceGroupVO vo = deviceGroupService.getGroup(id);
        return Result.success(vo);
    }

    /**
     * 删除设备分组
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteGroup(@PathVariable("id") String id) {
        deviceGroupService.deleteGroup(id);
        return Result.success();
    }

    /**
     * 查询租户下所有分组
     */
    @GetMapping
    public Result<List<DeviceGroupVO>> listByTenantId(@RequestParam("tenantId") Long tenantId) {
        List<DeviceGroupVO> groups = deviceGroupService.listByTenantId(tenantId);
        return Result.success(groups);
    }

    /**
     * 查询父分组下的子分组
     */
    @GetMapping("/children")
    public Result<List<DeviceGroupVO>> listByParentId(@RequestParam("parentId") String parentId) {
        List<DeviceGroupVO> groups = deviceGroupService.listByParentId(parentId);
        return Result.success(groups);
    }
}