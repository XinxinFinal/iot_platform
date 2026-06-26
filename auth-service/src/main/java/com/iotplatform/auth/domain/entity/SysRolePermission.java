package com.iotplatform.auth.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * 角色权限关联实体
 *
 * @author IoT Platform
 * @date 2026-04-29
 */
@Data
@TableName("sys_role_permission")
public class SysRolePermission implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 角色ID */
    private String roleId;

    /** 权限ID */
    private String permissionId;
}
