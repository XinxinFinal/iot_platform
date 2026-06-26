package com.iotplatform.auth.interfaces.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 菜单响应
 *
 * @author IoT Platform
 * @date 2026-05-16
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MenuVO {

    /** 菜单ID (雪花算法生成) */
    private Long id;

    /** 父菜单ID (雪花算法生成) */
    private Long parentId;

    /** 菜单代码 */
    private String menuCode;

    /** 菜单名称 */
    private String menuName;

    /** 菜单类型 */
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

    /** 是否外链 */
    private Integer externalLink;

    /** 是否显示 */
    private Integer visible;

    /** 排序 */
    private Integer sortOrder;

    /** 状态 */
    private String status;

    /** 创建时间 */
    private LocalDateTime createdTime;

    /** 更新时间 */
    private LocalDateTime updatedTime;
}