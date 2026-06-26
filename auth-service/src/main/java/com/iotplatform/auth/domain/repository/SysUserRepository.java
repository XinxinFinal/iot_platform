package com.iotplatform.auth.domain.repository;

import com.iotplatform.auth.domain.entity.SysUser;

import java.util.List;

/**
 * 用户仓储接口
 *
 * @author IoT Platform
 * @date 2026-04-29
 */
public interface SysUserRepository {

    /**
     * 根据ID查询
     */
    SysUser findById(String id);

    /**
     * 根据用户名查询
     */
    SysUser findByUsername(String username);

    /**
     * 根据手机号查询
     */
    SysUser findByPhone(String phone);

    /**
     * 根据邮箱查询
     */
    SysUser findByEmail(String email);

    /**
     * 保存用户
     */
    SysUser save(SysUser user);

    /**
     * 更新用户
     */
    SysUser update(SysUser user);

    /**
     * 删除用户
     */
    void deleteById(String id);

    /**
     * 根据用户名列表查询
     */
    List<SysUser> findByUsernameList(List<String> usernames);

    /**
     * 判断用户名是否存在
     */
    boolean existsByUsername(String username);

    /**
     * 判断手机号是否存在
     */
    boolean existsByPhone(String phone);
}
