package com.iotplatform.auth.domain.repository;

import com.iotplatform.auth.domain.entity.SysMenu;

import java.util.List;

/**
 * 菜单仓储接口
 *
 * @author IoT Platform
 * @date 2026-04-29
 */
public interface SysMenuRepository {

    /**
     * 根据ID查询
     */
    SysMenu findById(String id);

    /**
     * 查询所有菜单
     */
    List<SysMenu> findAll();

    /**
     * 根据菜单代码查询
     */
    SysMenu findByMenuCode(String menuCode);

    /**
     * 根据父ID查询子菜单
     */
    List<SysMenu> findByParentId(String parentId);

    /**
     * 根据角色ID查询菜单列表
     */
    List<SysMenu> findByRoleId(String roleId);

    /**
     * 根据用户ID查询菜单树
     */
    List<SysMenu> findMenuTreeByUserId(String userId);

    /**
     * 根据权限代码列表查询菜单
     */
    List<SysMenu> findByPermissionCodes(List<String> permissionCodes);

    /**
     * 保存菜单
     */
    SysMenu save(SysMenu menu);

    /**
     * 更新菜单
     */
    SysMenu update(SysMenu menu);

    /**
     * 删除菜单
     */
    void deleteById(String id);
}
