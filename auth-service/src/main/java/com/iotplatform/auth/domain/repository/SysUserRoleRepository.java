package com.iotplatform.auth.domain.repository;

import com.iotplatform.auth.domain.entity.SysUserRole;

import java.util.List;

/**
 * 用户角色关联仓储接口
 *
 * @author IoT Platform
 * @date 2026-05-10
 */
public interface SysUserRoleRepository {

    /**
     * 根据用户ID删除角色关联
     */
    void deleteByUserId(Long userId);

    /**
     * 批量保存用户角色关联
     */
    void batchSave(List<SysUserRole> userRoles);
}