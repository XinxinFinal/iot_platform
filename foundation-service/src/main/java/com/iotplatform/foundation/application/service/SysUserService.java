package com.iotplatform.foundation.application.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.iotplatform.foundation.domain.entity.SysUser;
import com.iotplatform.foundation.domain.repository.SysUserRepository;
import com.iotplatform.framework.common.exception.BusinessException;
import com.iotplatform.framework.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SysUserService {

    private final SysUserRepository sysUserRepository;

    public IPage<SysUser> getPage(Long tenantId, SysUser query, int current, int size) {
        return sysUserRepository.findPage(tenantId, query, current, size);
    }

    public SysUser getById(String id) {
        return sysUserRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
    }

    public SysUser getByUsername(String username) {
        return sysUserRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));
    }

    public SysUser create(SysUser user) {
        // 检查用户名唯一性（同一租户内）
        sysUserRepository.findByUsernameAndTenantId(user.getUsername(), user.getTenantId())
                .ifPresent(u -> { throw new BusinessException("Username already exists in this tenant"); });

        user.setStatus("NORMAL");
        return sysUserRepository.save(user);
    }

    public SysUser update(String id, SysUser user) {
        SysUser existing = getById(id);
        existing.setNickname(user.getNickname());
        existing.setPhone(user.getPhone());
        existing.setEmail(user.getEmail());
        existing.setAvatar(user.getAvatar());
        existing.setStatus(user.getStatus());
        return sysUserRepository.update(existing);
    }

    public void delete(String id) {
        getById(id); // 确保存在
        sysUserRepository.delete(id);
    }

    public void resetPassword(String id, String newPassword) {
        SysUser user = getById(id);
        user.setPassword(newPassword);
        sysUserRepository.updatePassword(id, newPassword);
    }
}