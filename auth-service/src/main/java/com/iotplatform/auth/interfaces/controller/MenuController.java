package com.iotplatform.auth.interfaces.controller;

import com.iotplatform.auth.application.service.MenuService;
import com.iotplatform.auth.interfaces.dto.request.CreateMenuCommand;
import com.iotplatform.auth.interfaces.dto.request.UpdateMenuCommand;
import com.iotplatform.auth.interfaces.dto.response.MenuTreeVO;
import com.iotplatform.auth.interfaces.dto.response.MenuVO;
import com.iotplatform.framework.common.result.Result;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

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
     * 获取菜单树
     */
    @GetMapping("/tree")
    public Result<List<MenuTreeVO>> getMenuTree(
            @RequestParam(name = "userId", required = false) Long userId) {
        List<MenuTreeVO> menuTree;
        if (userId != null) {
            menuTree = menuService.getMenuTreeByUserId(userId);
        } else {
            menuTree = menuService.getAllMenuTree();
        }
        return Result.success(menuTree);
    }

    /**
     * 获取菜单详情
     */
    @GetMapping("/{id}")
    public Result<MenuVO> getMenuById(@PathVariable(name = "id") Long id) {
        MenuVO menu = menuService.getById(id);
        return Result.success(menu);
    }

    /**
     * 创建菜单
     */
    @PostMapping
    public Result<MenuVO> createMenu(@Valid @RequestBody CreateMenuCommand command) {
        MenuVO menu = menuService.create(command);
        return Result.success(menu);
    }

    /**
     * 更新菜单
     */
    @PutMapping("/{id}")
    public Result<MenuVO> updateMenu(
            @PathVariable(name = "id") Long id,
            @RequestBody UpdateMenuCommand command) {
        MenuVO menu = menuService.update(id, command);
        return Result.success(menu);
    }

    /**
     * 删除菜单
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteMenu(@PathVariable(name = "id") Long id) {
        menuService.delete(id);
        return Result.success();
    }
}