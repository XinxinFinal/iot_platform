package com.iotplatform.foundation.domain.repository;

import com.iotplatform.foundation.domain.entity.SysUser;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.Optional;

public interface SysUserRepository {

    IPage<SysUser> findPage(Long tenantId, SysUser query, int current, int size);

    Optional<SysUser> findById(String id);

    Optional<SysUser> findByUsername(String username);

    Optional<SysUser> findByUsernameAndTenantId(String username, Long tenantId);

    SysUser save(SysUser user);

    SysUser update(SysUser user);

    void delete(String id);

    void updatePassword(String id, String password);
}