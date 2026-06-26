package com.iotplatform.auth.interfaces.controller;

import com.iotplatform.auth.application.service.UserService;
import com.iotplatform.auth.interfaces.dto.request.CreateUserCommand;
import com.iotplatform.auth.interfaces.dto.request.UpdateUserCommand;
import com.iotplatform.auth.interfaces.dto.request.UserQuery;
import com.iotplatform.auth.interfaces.dto.response.UserVO;
import com.iotplatform.framework.common.result.PageResult;
import com.iotplatform.framework.common.result.Result;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户控制器
 *
 * @author IoT Platform
 * @date 2026-04-29
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * 创建用户
     */
    @PostMapping
    public Result<UserVO> createUser(@Valid @RequestBody CreateUserCommand command) {
        UserVO userVO = userService.createUser(command);
        return Result.success(userVO);
    }

    /**
     * 更新用户
     */
    @PutMapping("/{id}")
    public Result<UserVO> updateUser(
            @PathVariable("id") Long id,
            @Valid @RequestBody UpdateUserCommand command) {
        UserVO userVO = userService.updateUser(id, command);
        return Result.success(userVO);
    }

    /**
     * 删除用户
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteUser(@PathVariable("id") Long id) {
        userService.deleteUser(id);
        return Result.success();
    }

    /**
     * 获取用户详情
     */
    @GetMapping("/{id}")
    public Result<UserVO> getUserById(@PathVariable("id") Long id) {
        UserVO userVO = userService.getUserById(id);
        return Result.success(userVO);
    }

    /**
     * 查询用户列表 (分页)
     */
    @GetMapping
    public Result<PageResult<UserVO>> queryUsers(UserQuery query) {
        PageResult<UserVO> pageResult = userService.queryPage(query);
        return Result.success(pageResult);
    }

    /**
     * 重置密码
     */
    @PutMapping("/{id}/password")
    public Result<Void> resetPassword(
            @PathVariable("id") Long id,
            @RequestParam("newPassword") String newPassword) {
        userService.resetPassword(id, newPassword);
        return Result.success();
    }

    /**
     * 分配角色
     */
    @PutMapping("/{id}/roles")
    public Result<Void> assignRoles(
            @PathVariable("id") Long id,
            @RequestBody List<Long> roleIds) {
        userService.assignRoles(id, roleIds);
        return Result.success();
    }
}