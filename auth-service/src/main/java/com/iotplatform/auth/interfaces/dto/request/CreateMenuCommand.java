package com.iotplatform.auth.interfaces.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 创建菜单请求
 *
 * @author IoT Platform
 * @date 2026-05-16
 */
@Data
public class CreateMenuCommand {

    /** 父菜单ID (雪花算法生成) */
    private Long parentId;

    /** 菜单代码 */
    @NotBlank(message = "Menu code is required")
    private String menuCode;

    /** 菜单名称 */
    @NotBlank(message = "Menu name is required")
    private String menuName;

    /** 菜单类型: DIRECTORY=目录, MENU=菜单, BUTTON=按钮 */
    @NotBlank(message = "Menu type is required")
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

    /** 状态 */
    private String status;
}