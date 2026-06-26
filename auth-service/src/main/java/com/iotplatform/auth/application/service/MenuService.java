package com.iotplatform.auth.application.service;

import com.iotplatform.auth.domain.entity.SysMenu;
import com.iotplatform.auth.domain.repository.SysMenuRepository;
import com.iotplatform.auth.interfaces.dto.request.CreateMenuCommand;
import com.iotplatform.auth.interfaces.dto.request.UpdateMenuCommand;
import com.iotplatform.auth.interfaces.dto.response.MenuTreeVO;
import com.iotplatform.auth.interfaces.dto.response.MenuVO;
import com.iotplatform.framework.common.exception.BusinessException;
import com.iotplatform.framework.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 菜单服务
 *
 * @author IoT Platform
 * @date 2026-04-29
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MenuService {

    private final SysMenuRepository sysMenuRepository;

    /**
     * 获取用户菜单树
     */
    public List<MenuTreeVO> getMenuTreeByUserId(Long userId) {
        List<SysMenu> menus = sysMenuRepository.findMenuTreeByUserId(userId);
        return buildMenuTree(menus);
    }

    /**
     * 获取所有菜单树 (平台级)
     */
    public List<MenuTreeVO> getAllMenuTree() {
        List<SysMenu> menus = sysMenuRepository.findAll();
        return buildMenuTree(menus);
    }

    /**
     * 获取菜单详情
     */
    public MenuVO getById(Long id) {
        SysMenu menu = sysMenuRepository.findById(id);
        if (menu == null) {
            throw new ResourceNotFoundException("Menu not found: " + id);
        }
        return convertToMenuVO(menu);
    }

    /**
     * 创建菜单
     */
    public MenuVO create(CreateMenuCommand command) {
        // 检查菜单代码唯一性
        if (sysMenuRepository.findByMenuCode(command.getMenuCode()) != null) {
            throw new BusinessException("Menu code already exists");
        }

        SysMenu menu = new SysMenu();
        menu.setParentId(command.getParentId());
        menu.setMenuCode(command.getMenuCode());
        menu.setMenuName(command.getMenuName());
        menu.setMenuType(command.getMenuType());
        menu.setPermissionCode(command.getPermissionCode());
        menu.setPath(command.getPath());
        menu.setComponent(command.getComponent());
        menu.setRedirect(command.getRedirect());
        menu.setIcon(command.getIcon());
        menu.setExternalLink(command.getExternalLink() != null ? command.getExternalLink() : 0);
        menu.setVisible(command.getVisible() != null ? command.getVisible() : 1);
        menu.setSortOrder(command.getSortOrder() != null ? command.getSortOrder() : 0);
        menu.setStatus(command.getStatus() != null ? command.getStatus() : "ACTIVE");

        SysMenu saved = sysMenuRepository.save(menu);
        return convertToMenuVO(saved);
    }

    /**
     * 更新菜单
     */
    public MenuVO update(Long id, UpdateMenuCommand command) {
        SysMenu menu = sysMenuRepository.findById(id);
        if (menu == null) {
            throw new ResourceNotFoundException("Menu not found: " + id);
        }

        if (command.getParentId() != null) {
            menu.setParentId(command.getParentId());
        }
        if (command.getMenuCode() != null) {
            menu.setMenuCode(command.getMenuCode());
        }
        if (command.getMenuName() != null) {
            menu.setMenuName(command.getMenuName());
        }
        if (command.getMenuType() != null) {
            menu.setMenuType(command.getMenuType());
        }
        if (command.getPermissionCode() != null) {
            menu.setPermissionCode(command.getPermissionCode());
        }
        if (command.getPath() != null) {
            menu.setPath(command.getPath());
        }
        if (command.getComponent() != null) {
            menu.setComponent(command.getComponent());
        }
        if (command.getRedirect() != null) {
            menu.setRedirect(command.getRedirect());
        }
        if (command.getIcon() != null) {
            menu.setIcon(command.getIcon());
        }
        if (command.getExternalLink() != null) {
            menu.setExternalLink(command.getExternalLink());
        }
        if (command.getVisible() != null) {
            menu.setVisible(command.getVisible());
        }
        if (command.getSortOrder() != null) {
            menu.setSortOrder(command.getSortOrder());
        }
        if (command.getStatus() != null) {
            menu.setStatus(command.getStatus());
        }

        SysMenu updated = sysMenuRepository.update(menu);
        return convertToMenuVO(updated);
    }

    /**
     * 删除菜单
     */
    public void delete(Long id) {
        SysMenu menu = sysMenuRepository.findById(id);
        if (menu == null) {
            throw new ResourceNotFoundException("Menu not found: " + id);
        }

        // 检查是否有子菜单
        List<SysMenu> children = sysMenuRepository.findByParentId(id);
        if (children != null && !children.isEmpty()) {
            throw new BusinessException("Cannot delete menu with children");
        }

        sysMenuRepository.deleteById(id);
    }

    /**
     * 构建菜单树
     */
    private List<MenuTreeVO> buildMenuTree(List<SysMenu> menus) {
        if (menus == null || menus.isEmpty()) {
            return new ArrayList<>();
        }

        // 转换为VO
        List<MenuTreeVO> voList = menus.stream()
                .map(this::convertToMenuTreeVO)
                .collect(Collectors.toList());

        // 按parentId分组
        Map<Long, List<MenuTreeVO>> groupedByParent = voList.stream()
                .collect(Collectors.groupingBy(
                        vo -> vo.getParentId() != null ? vo.getParentId() : 0L
                ));

        // 递归构建树
        return buildTreeRecursive(0L, groupedByParent);
    }

    /**
     * 递归构建菜单树
     */
    private List<MenuTreeVO> buildTreeRecursive(Long parentId,
                                                Map<Long, List<MenuTreeVO>> groupedByParent) {
        List<MenuTreeVO> children = groupedByParent.get(parentId);
        if (children == null || children.isEmpty()) {
            return new ArrayList<>();
        }

        List<MenuTreeVO> result = new ArrayList<>();
        for (MenuTreeVO menu : children) {
            List<MenuTreeVO> subChildren = buildTreeRecursive(menu.getId(), groupedByParent);
            menu.setChildren(subChildren);
            result.add(menu);
        }

        // 按排序字段排序
        result.sort((a, b) -> {
            Integer sortA = a.getSortOrder() != null ? a.getSortOrder() : 0;
            Integer sortB = b.getSortOrder() != null ? b.getSortOrder() : 0;
            return sortA.compareTo(sortB);
        });

        return result;
    }

    /**
     * 转换菜单实体为VO
     */
    private MenuVO convertToMenuVO(SysMenu menu) {
        return MenuVO.builder()
                .id(menu.getId())
                .parentId(menu.getParentId())
                .menuCode(menu.getMenuCode())
                .menuName(menu.getMenuName())
                .menuType(menu.getMenuType())
                .permissionCode(menu.getPermissionCode())
                .path(menu.getPath())
                .component(menu.getComponent())
                .redirect(menu.getRedirect())
                .icon(menu.getIcon())
                .externalLink(menu.getExternalLink())
                .visible(menu.getVisible())
                .sortOrder(menu.getSortOrder())
                .status(menu.getStatus())
                .createdTime(menu.getCreatedTime())
                .updatedTime(menu.getUpdatedTime())
                .build();
    }

    /**
     * 转换菜单实体为树形VO
     */
    private MenuTreeVO convertToMenuTreeVO(SysMenu menu) {
        return MenuTreeVO.builder()
                .id(menu.getId())
                .parentId(menu.getParentId())
                .menuCode(menu.getMenuCode())
                .menuName(menu.getMenuName())
                .menuType(menu.getMenuType())
                .path(menu.getPath())
                .component(menu.getComponent())
                .icon(menu.getIcon())
                .externalLink(menu.getExternalLink())
                .visible(menu.getVisible())
                .sortOrder(menu.getSortOrder())
                .build();
    }
}