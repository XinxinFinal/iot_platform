package com.iotplatform.auth.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 权限实体
 *
 * @author IoT Platform
 * @date 2026-04-29
 */
@Data
@TableName("sys_permission")
public class SysPermission implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 权限ID */
    @TableId(type = AssignType.ASSIGN_ID)
    private String id;

    /** 权限代码 */
    private String permissionCode;

    /** 权限名称 */
    private String permissionName;

    /** 权限类型: MENU=菜单权限, BUTTON=按钮权限, API=接口权限 */
    private String permissionType;

    /** 菜单ID (关联sys_menu) */
    private String menuId;

    /** 描述 */
    private String description;

    /** 状态: NORMAL=正常, DISABLED=禁用 */
    private String status;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /** 更新时间 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    /** 删除标记 */
    @TableLogic
    private Integer deleted;
}
