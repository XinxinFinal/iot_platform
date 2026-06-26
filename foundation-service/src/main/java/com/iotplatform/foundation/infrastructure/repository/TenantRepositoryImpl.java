package com.iotplatform.foundation.infrastructure.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.iotplatform.foundation.domain.entity.Tenant;
import com.iotplatform.foundation.domain.repository.TenantRepository;
import com.iotplatform.foundation.infrastructure.mapper.TenantMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class TenantRepositoryImpl implements TenantRepository {

    private final TenantMapper tenantMapper;

    @Override
    public IPage<Tenant> findPage(Tenant query, int current, int size) {
        LambdaQueryWrapper<Tenant> wrapper = new LambdaQueryWrapper<>();
        if (query.getTenantName() != null) {
            wrapper.like(Tenant::getTenantName, query.getTenantName());
        }
        if (query.getTenantCode() != null) {
            wrapper.eq(Tenant::getTenantCode, query.getTenantCode());
        }
        if (query.getStatus() != null) {
            wrapper.eq(Tenant::getStatus, query.getStatus());
        }
        wrapper.orderByDesc(Tenant::getCreatedTime);
        return tenantMapper.selectPage(new Page<>(current, size), wrapper);
    }

    @Override
    public Optional<Tenant> findById(Long id) {
        Tenant tenant = tenantMapper.selectById(id);
        return Optional.ofNullable(tenant);
    }

    @Override
    public Optional<Tenant> findByCode(String tenantCode) {
        LambdaQueryWrapper<Tenant> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Tenant::getTenantCode, tenantCode);
        Tenant tenant = tenantMapper.selectOne(wrapper);
        return Optional.ofNullable(tenant);
    }

    @Override
    public Tenant save(Tenant tenant) {
        tenantMapper.insert(tenant);
        return tenant;
    }

    @Override
    public Tenant update(Tenant tenant) {
        tenantMapper.updateById(tenant);
        return tenant;
    }

    @Override
    public void delete(Long id) {
        tenantMapper.deleteById(id);
    }
}