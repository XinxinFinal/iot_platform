package com.iotplatform.foundation.interfaces.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.iotplatform.foundation.application.service.SysUserService;
import com.iotplatform.foundation.domain.entity.SysUser;
import com.iotplatform.foundation.interfaces.dto.request.CreateSysUserCommand;
import com.iotplatform.foundation.interfaces.dto.request.ResetPasswordCommand;
import com.iotplatform.foundation.interfaces.dto.request.SysUserQuery;
import com.iotplatform.foundation.interfaces.dto.request.UpdateSysUserCommand;
import com.iotplatform.foundation.interfaces.dto.response.SysUserVO;
import com.iotplatform.framework.common.result.PageResult;
import com.iotplatform.framework.common.result.Result;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class SysUserController {

    private final SysUserService sysUserService;

    @GetMapping
    public Result<PageResult<SysUserVO>> getPage(
            @RequestParam(required = false) Long tenantId,
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size,
            SysUserQuery query) {
        SysUser user = new SysUser();
        BeanUtils.copyProperties(query, user);
        IPage<SysUser> page = sysUserService.getPage(tenantId, user, current, size);
        return Result.success(PageResult.of(
                page.getRecords().stream().map(this::convertToVO).toList(),
                page.getTotal(),
                page.getCurrent(),
                page.getSize()
        ));
    }

    @GetMapping("/{id}")
    public Result<SysUserVO> getById(@PathVariable String id) {
        SysUser user = sysUserService.getById(id);
        return Result.success(convertToVO(user));
    }

    @PostMapping
    public Result<SysUserVO> create(@Valid @RequestBody CreateSysUserCommand command) {
        SysUser user = new SysUser();
        BeanUtils.copyProperties(command, user);
        SysUser created = sysUserService.create(user);
        return Result.success(convertToVO(created));
    }

    @PutMapping("/{id}")
    public Result<SysUserVO> update(@PathVariable String id, @RequestBody UpdateSysUserCommand command) {
        SysUser user = new SysUser();
        BeanUtils.copyProperties(command, user);
        SysUser updated = sysUserService.update(id, user);
        return Result.success(convertToVO(updated));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable String id) {
        sysUserService.delete(id);
        return Result.success();
    }

    @PostMapping("/{id}/password/reset")
    public Result<Void> resetPassword(@PathVariable String id, @RequestBody ResetPasswordCommand command) {
        sysUserService.resetPassword(id, command.getNewPassword());
        return Result.success();
    }

    private SysUserVO convertToVO(SysUser user) {
        return SysUserVO.builder()
                .id(user.getId())
                .tenantId(user.getTenantId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .phone(user.getPhone())
                .email(user.getEmail())
                .avatar(user.getAvatar())
                .status(user.getStatus())
                .lastLoginTime(user.getLastLoginTime())
                .lastLoginIp(user.getLastLoginIp())
                .createdTime(user.getCreatedTime())
                .build();
    }
}