package com.iotplatform.auth.infrastructure.repository;

import com.iotplatform.auth.domain.entity.SysMenu;
import com.iotplatform.auth.domain.repository.SysMenuRepository;
import com.iotplatform.auth.infrastructure.mapper.SysMenuMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 菜单仓储实现
 *
 * @author IoT Platform
 * @date 2026-04-29
 */
@Repository
@RequiredArgsConstructor
public class SysMenuRepositoryImpl implements SysMenuRepository {

    private final SysMenuMapper sysMenuMapper;

    @Override
    public SysMenu findById(String id) {
        return sysMenuMapper.selectById(id);
    }

    @Override
    public List<SysMenu> findAll() {
        return sysMenuMapper.selectList(null);
    }

    @Override
    public SysMenu findByMenuCode(String menuCode) {
        return sysMenuMapper.selectByMenuCode(menuCode);
    }

    @Override
    public List<SysMenu> findByParentId(String parentId) {
        return sysMenuMapper.selectByParentId(parentId);
    }

    @Override
    public List<SysMenu> findByRoleId(String roleId) {
        return sysMenuMapper.selectByRoleId(roleId);
    }

    @Override
    public List<SysMenu> findMenuTreeByUserId(String userId) {
        return sysMenuMapper.selectMenuTreeByUserId(userId);
    }

    @Override
    public List<SysMenu> findByPermissionCodes(List<String> permissionCodes) {
        if (permissionCodes == null || permissionCodes.isEmpty()) {
            return List.of();
        }
        return sysMenuMapper.selectByPermissionCodes(permissionCodes);
    }

    @Override
    public SysMenu save(SysMenu menu) {
        sysMenuMapper.insert(menu);
        return menu;
    }

    @Override
    public SysMenu update(SysMenu menu) {
        sysMenuMapper.updateById(menu);
        return menu;
    }

    @Override
    public void deleteById(String id) {
        sysMenuMapper.deleteById(id);
    }
}
