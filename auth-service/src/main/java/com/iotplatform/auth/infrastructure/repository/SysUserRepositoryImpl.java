package com.iotplatform.auth.infrastructure.repository;

import com.iotplatform.auth.domain.entity.SysUser;
import com.iotplatform.auth.domain.repository.SysUserRepository;
import com.iotplatform.auth.infrastructure.mapper.SysUserMapper;
import com.iotplatform.framework.common.util.IdGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 用户仓储实现
 *
 * @author IoT Platform
 * @date 2026-04-29
 */
@Repository
@RequiredArgsConstructor
public class SysUserRepositoryImpl implements SysUserRepository {

    private final SysUserMapper sysUserMapper;

    @Override
    public SysUser findById(Long id) {
        return sysUserMapper.selectById(id);
    }

    @Override
    public SysUser findByUsername(String username) {
        return sysUserMapper.selectByUsername(username);
    }

    @Override
    public SysUser findByPhone(String phone) {
        return sysUserMapper.selectByPhone(phone);
    }

    @Override
    public SysUser findByEmail(String email) {
        return sysUserMapper.selectByEmail(email);
    }

    @Override
    public SysUser save(SysUser user) {
        if (user.getId() == null) {
            user.setId(IdGenerator.nextId());
        }
        sysUserMapper.insert(user);
        return user;
    }

    @Override
    public SysUser update(SysUser user) {
        sysUserMapper.updateById(user);
        return user;
    }

    @Override
    public void deleteById(Long id) {
        sysUserMapper.deleteById(id);
    }

    @Override
    public List<SysUser> findByUsernameList(List<Long> usernames) {
        if (usernames == null || usernames.isEmpty()) {
            return List.of();
        }
        return sysUserMapper.selectByUsernameList(usernames);
    }

    @Override
    public boolean existsByUsername(String username) {
        return sysUserMapper.countByUsername(username) > 0;
    }

    @Override
    public boolean existsByPhone(String phone) {
        return sysUserMapper.countByPhone(phone) > 0;
    }
}
