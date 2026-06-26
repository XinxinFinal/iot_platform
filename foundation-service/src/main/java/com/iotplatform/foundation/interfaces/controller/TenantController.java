package com.iotplatform.foundation.interfaces.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.iotplatform.foundation.application.service.TenantService;
import com.iotplatform.foundation.domain.entity.Tenant;
import com.iotplatform.foundation.interfaces.dto.request.CreateTenantCommand;
import com.iotplatform.foundation.interfaces.dto.request.TenantQuery;
import com.iotplatform.foundation.interfaces.dto.request.UpdateTenantCommand;
import com.iotplatform.foundation.interfaces.dto.response.TenantVO;
import com.iotplatform.framework.common.result.PageResult;
import com.iotplatform.framework.common.result.Result;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/tenants")
@RequiredArgsConstructor
public class TenantController {

    private final TenantService tenantService;

    @GetMapping
    public Result<PageResult<TenantVO>> getPage(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size,
            TenantQuery query) {
        Tenant tenant = new Tenant();
        BeanUtils.copyProperties(query, tenant);
        IPage<Tenant> page = tenantService.getPage(tenant, current, size);
        return Result.success(PageResult.of(
                page.getRecords().stream().map(this::convertToVO).toList(),
                page.getTotal(),
                page.getCurrent(),
                page.getSize()
        ));
    }

    @GetMapping("/{id}")
    public Result<TenantVO> getById(@PathVariable Long id) {
        Tenant tenant = tenantService.getById(id);
        return Result.success(convertToVO(tenant));
    }

    @PostMapping
    public Result<TenantVO> create(@Valid @RequestBody CreateTenantCommand command) {
        Tenant tenant = new Tenant();
        BeanUtils.copyProperties(command, tenant);
        Tenant created = tenantService.create(tenant);
        return Result.success(convertToVO(created));
    }

    @PutMapping("/{id}")
    public Result<TenantVO> update(@PathVariable Long id, @RequestBody UpdateTenantCommand command) {
        Tenant tenant = new Tenant();
        BeanUtils.copyProperties(command, tenant);
        Tenant updated = tenantService.update(id, tenant);
        return Result.success(convertToVO(updated));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        tenantService.delete(id);
        return Result.success();
    }

    @PatchMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        tenantService.updateStatus(id, status);
        return Result.success();
    }

    private TenantVO convertToVO(Tenant tenant) {
        return TenantVO.builder()
                .id(tenant.getId())
                .tenantCode(tenant.getTenantCode())
                .tenantName(tenant.getTenantName())
                .contactName(tenant.getContactName())
                .contactPhone(tenant.getContactPhone())
                .contactEmail(tenant.getContactEmail())
                .status(tenant.getStatus())
                .expireTime(tenant.getExpireTime())
                .packageLevel(tenant.getPackageLevel())
                .maxUsers(tenant.getMaxUsers())
                .description(tenant.getDescription())
                .createdTime(tenant.getCreatedTime())
                .build();
    }
}