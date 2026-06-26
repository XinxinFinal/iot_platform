package com.iotplatform.auth.domain.repository;

import com.iotplatform.auth.domain.entity.SysRole;

import java.util.List;

/**
 * 角色仓储接口
 *
 * @author IoT Platform
 * @date 2026-04-29
 */
public interface SysRoleRepository {

    /**
     * 根据ID查询
     */
    SysRole findById(String id);

    /**
     * 根据角色代码查询
     */
    SysRole findByRoleCode(String roleCode);

    /**
     * 查询所有角色
     */
    List<SysRole> findAll();

    /**
     * 根据用户ID查询角色列表
     */
    List<SysRole> findByUserId(String userId);

    /**
     * 保存角色
     */
    SysRole save(SysRole role);

    /**
     * 更新角色
     */
    SysRole update(SysRole role);

    /**
     * 删除角色
     */
    void deleteById(String id);
}
