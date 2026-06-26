package com.iotplatform.auth.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.iotplatform.auth.domain.entity.SysMenu;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 菜单 Mapper
 *
 * @author IoT Platform
 * @date 2026-04-29
 */
@Mapper
public interface SysMenuMapper extends BaseMapper<SysMenu> {

    /**
     * 根据菜单代码查询
     */
    SysMenu selectByMenuCode(@Param("menuCode") String menuCode);

    /**
     * 根据父ID查询子菜单
     */
    List<SysMenu> selectByParentId(@Param("parentId") String parentId);

    /**
     * 根据角色ID查询菜单列表
     */
    List<SysMenu> selectByRoleId(@Param("roleId") String roleId);

    /**
     * 根据用户ID查询菜单树
     */
    List<SysMenu> selectMenuTreeByUserId(@Param("userId") String userId);

    /**
     * 根据权限代码列表查询菜单
     */
    List<SysMenu> selectByPermissionCodes(@Param("permissionCodes") List<String> permissionCodes);
}
