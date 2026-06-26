package com.iotplatform.auth.application.service;

import com.iotplatform.auth.domain.entity.SysMenu;
import com.iotplatform.auth.domain.repository.SysMenuRepository;
import com.iotplatform.auth.interfaces.dto.response.MenuTreeVO;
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
    public List<MenuTreeVO> getMenuTreeByUserId(String userId) {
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
        Map<String, List<MenuTreeVO>> groupedByParent = voList.stream()
                .collect(Collectors.groupingBy(
                        vo -> vo.getParentId() != null ? vo.getParentId() : "root"
                ));

        // 递归构建树
        return buildTreeRecursive("root", groupedByParent);
    }

    /**
     * 递归构建菜单树
     */
    private List<MenuTreeVO> buildTreeRecursive(String parentId,
                                                Map<String, List<MenuTreeVO>> groupedByParent) {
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
