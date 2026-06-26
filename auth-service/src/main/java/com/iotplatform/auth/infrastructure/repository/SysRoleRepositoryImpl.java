package com.iotplatform.auth.infrastructure.repository;

import com.iotplatform.auth.domain.entity.SysRole;
import com.iotplatform.auth.domain.repository.SysRoleRepository;
import com.iotplatform.auth.infrastructure.mapper.SysRoleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 角色仓储实现
 *
 * @author IoT Platform
 * @date 2026-04-29
 */
@Repository
@RequiredArgsConstructor
public class SysRoleRepositoryImpl implements SysRoleRepository {

    private final SysRoleMapper sysRoleMapper;

    @Override
    public SysRole findById(String id) {
        return sysRoleMapper.selectById(id);
    }

    @Override
    public SysRole findByRoleCode(String roleCode) {
        return sysRoleMapper.selectByRoleCode(roleCode);
    }

    @Override
    public List<SysRole> findAll() {
        return sysRoleMapper.selectList(null);
    }

    @Override
    public List<SysRole> findByUserId(String userId) {
        return sysRoleMapper.selectByUserId(userId);
    }

    @Override
    public SysRole save(SysRole role) {
        sysRoleMapper.insert(role);
        return role;
    }

    @Override
    public SysRole update(SysRole role) {
        sysRoleMapper.updateById(role);
        return role;
    }

    @Override
    public void deleteById(String id) {
        sysRoleMapper.deleteById(id);
    }
}
