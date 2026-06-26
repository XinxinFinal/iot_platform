package com.iotplatform.auth.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * 用户角色关联实体
 *
 * @author IoT Platform
 * @date 2026-04-29
 */
@Data
@TableName("sys_user_role")
public class SysUserRole implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 用户ID (雪花算法生成) */
    private Long userId;

    /** 角色ID (雪花算法生成) */
    private Long roleId;
}
