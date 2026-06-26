package com.iotplatform.auth.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.iotplatform.auth.domain.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户 Mapper
 *
 * @author IoT Platform
 * @date 2026-04-29
 */
@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {

    /**
     * 根据用户名查询
     */
    SysUser selectByUsername(@Param("username") String username);

    /**
     * 根据手机号查询
     */
    SysUser selectByPhone(@Param("phone") String phone);

    /**
     * 根据邮箱查询
     */
    SysUser selectByEmail(@Param("email") String email);

    /**
     * 根据用户名列表查询
     */
    List<SysUser> selectByUsernameList(@Param("usernames") List<String> usernames);

    /**
     * 判断用户名是否存在
     */
    int countByUsername(@Param("username") String username);

    /**
     * 判断手机号是否存在
     */
    int countByPhone(@Param("phone") String phone);
}
