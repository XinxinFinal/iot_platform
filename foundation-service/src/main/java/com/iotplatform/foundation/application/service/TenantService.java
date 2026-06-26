package com.iotplatform.foundation.application.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.iotplatform.foundation.domain.entity.Tenant;
import com.iotplatform.foundation.domain.repository.TenantRepository;
import com.iotplatform.framework.common.exception.BusinessException;
import com.iotplatform.framework.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TenantService {

    private final TenantRepository tenantRepository;

    public IPage<Tenant> getPage(Tenant query, int current, int size) {
        return tenantRepository.findPage(query, current, size);
    }

    public Tenant getById(Long id) {
        return tenantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found: " + id));
    }

    public Tenant getByCode(String tenantCode) {
        return tenantRepository.findByCode(tenantCode)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found: " + tenantCode));
    }

    public Tenant create(Tenant tenant) {
        // 检查编码唯一性
        if (tenantRepository.findByCode(tenant.getTenantCode()).isPresent()) {
            throw new BusinessException("Tenant code already exists");
        }
        tenant.setStatus(1); // 默认启用
        return tenantRepository.save(tenant);
    }

    public Tenant update(Long id, Tenant tenant) {
        Tenant existing = getById(id);
        existing.setTenantName(tenant.getTenantName());
        existing.setContactName(tenant.getContactName());
        existing.setContactPhone(tenant.getContactPhone());
        existing.setContactEmail(tenant.getContactEmail());
        existing.setExpireTime(tenant.getExpireTime());
        existing.setPackageLevel(tenant.getPackageLevel());
        existing.setMaxUsers(tenant.getMaxUsers());
        existing.setDescription(tenant.getDescription());
        return tenantRepository.update(existing);
    }

    public void delete(Long id) {
        getById(id); // 确保存在
        tenantRepository.delete(id);
    }

    public void updateStatus(Long id, Integer status) {
        Tenant tenant = getById(id);
        tenant.setStatus(status);
        tenantRepository.update(tenant);
    }
}