package com.iotplatform.foundation.infrastructure.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.iotplatform.foundation.domain.entity.SysUser;
import com.iotplatform.foundation.domain.repository.SysUserRepository;
import com.iotplatform.foundation.infrastructure.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class SysUserRepositoryImpl implements SysUserRepository {

    private final SysUserMapper sysUserMapper;

    @Override
    public IPage<SysUser> findPage(Long tenantId, SysUser query, int current, int size) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(tenantId != null, SysUser::getTenantId, tenantId);
        if (query.getUsername() != null) {
            wrapper.like(SysUser::getUsername, query.getUsername());
        }
        if (query.getNickname() != null) {
            wrapper.like(SysUser::getNickname, query.getNickname());
        }
        if (query.getStatus() != null) {
            wrapper.eq(SysUser::getStatus, query.getStatus());
        }
        wrapper.orderByDesc(SysUser::getCreatedTime);
        return sysUserMapper.selectPage(new Page<>(current, size), wrapper);
    }

    @Override
    public Optional<SysUser> findById(String id) {
        SysUser user = sysUserMapper.selectById(id);
        return Optional.ofNullable(user);
    }

    @Override
    public Optional<SysUser> findByUsername(String username) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getUsername, username);
        SysUser user = sysUserMapper.selectOne(wrapper);
        return Optional.ofNullable(user);
    }

    @Override
    public Optional<SysUser> findByUsernameAndTenantId(String username, Long tenantId) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getUsername, username);
        wrapper.eq(SysUser::getTenantId, tenantId);
        SysUser user = sysUserMapper.selectOne(wrapper);
        return Optional.ofNullable(user);
    }

    @Override
    public SysUser save(SysUser user) {
        sysUserMapper.insert(user);
        return user;
    }

    @Override
    public SysUser update(SysUser user) {
        sysUserMapper.updateById(user);
        return user;
    }

    @Override
    public void delete(String id) {
        sysUserMapper.deleteById(id);
    }

    @Override
    public void updatePassword(String id, String password) {
        SysUser user = new SysUser();
        user.setId(id);
        user.setPassword(password);
        sysUserMapper.updateById(user);
    }
}