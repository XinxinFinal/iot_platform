package com.iotplatform.auth.interfaces.controller;

import com.iotplatform.auth.application.service.MenuService;
import com.iotplatform.auth.interfaces.dto.response.MenuTreeVO;
import com.iotplatform.framework.common.result.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 菜单控制器
 *
 * @author IoT Platform
 * @date 2026-04-29
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/menus")
@RequiredArgsConstructor
public class MenuController {

    private final MenuService menuService;

    /**
     * 获取用户菜单树
     */
    @GetMapping("/tree")
    public Result<List<MenuTreeVO>> getMenuTree(
            @RequestParam(required = false) String userId) {
        // 如果没有提供userId，返回所有菜单树
        // TODO: 从安全上下文获取当前用户ID
        List<MenuTreeVO> menuTree;
        if (userId != null && !userId.isEmpty()) {
            menuTree = menuService.getMenuTreeByUserId(userId);
        } else {
            menuTree = menuService.getAllMenuTree();
        }
        return Result.success(menuTree);
    }
}
