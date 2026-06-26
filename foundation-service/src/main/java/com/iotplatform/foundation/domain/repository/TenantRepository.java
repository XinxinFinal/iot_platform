package com.iotplatform.foundation.domain.repository;

import com.iotplatform.foundation.domain.entity.Tenant;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.Optional;

public interface TenantRepository {

    IPage<Tenant> findPage(Tenant query, int current, int size);

    Optional<Tenant> findById(Long id);

    Optional<Tenant> findByCode(String tenantCode);

    Tenant save(Tenant tenant);

    Tenant update(Tenant tenant);

    void delete(Long id);
}