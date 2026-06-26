package com.iotplatform.auth.infrastructure.repository;

import com.iotplatform.auth.domain.entity.SysUserRole;
import com.iotplatform.auth.domain.repository.SysUserRoleRepository;
import com.iotplatform.auth.infrastructure.mapper.SysUserRoleMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 用户角色关联仓储实现
 *
 * @author IoT Platform
 * @date 2026-05-10
 */
@Slf4j
@Repository
@RequiredArgsConstructor
public class SysUserRoleRepositoryImpl implements SysUserRoleRepository {

    private final SysUserRoleMapper sysUserRoleMapper;

    @Override
    public void deleteByUserId(Long userId) {
        log.debug("删除用户角色关联, userId={}", userId);
        sysUserRoleMapper.deleteByUserId(userId);
    }

    @Override
    public void batchSave(List<SysUserRole> userRoles) {
        if (userRoles == null || userRoles.isEmpty()) {
            return;
        }
        log.debug("批量保存用户角色关联, count={}", userRoles.size());
        sysUserRoleMapper.batchInsert(userRoles);
    }
}