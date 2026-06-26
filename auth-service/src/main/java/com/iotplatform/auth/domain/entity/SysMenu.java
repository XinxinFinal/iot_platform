package com.iotplatform.auth.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 菜单实体
 *
 * @author IoT Platform
 * @date 2026-04-29
 */
@Data
@TableName("sys_menu")
public class SysMenu implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 菜单ID */
    @TableId(type = AssignType.ASSIGN_ID)
    private String id;

    /** 父菜单ID */
    private String parentId;

    /** 菜单代码 */
    private String menuCode;

    /** 菜单名称 */
    private String menuName;

    /** 菜单类型: DIRECTORY=目录, MENU=菜单, BUTTON=按钮 */
    private String menuType;

    /** 权限代码 */
    private String permissionCode;

    /** 路由路径 */
    private String path;

    /** 组件路径 */
    private String component;

    /** 重定向路径 */
    private String redirect;

    /** 图标 */
    private String icon;

    /** 是否外链: 0=否, 1=是 */
    private Integer externalLink;

    /** 是否显示: 0=隐藏, 1=显示 */
    private Integer visible;

    /** 排序 */
    private Integer sortOrder;

    /** 租户可见性: 0=平台级, 1=租户级 */
    private Integer tenantVisible;

    /** 状态: ACTIVE=激活, INACTIVE=停用 */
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
