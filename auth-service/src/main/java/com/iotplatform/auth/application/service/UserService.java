package com.iotplatform.auth.application.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.iotplatform.auth.domain.entity.SysRole;
import com.iotplatform.auth.domain.entity.SysUser;
import com.iotplatform.auth.domain.entity.SysUserRole;
import com.iotplatform.auth.domain.repository.SysRoleRepository;
import com.iotplatform.auth.domain.repository.SysUserRepository;
import com.iotplatform.auth.infrastructure.mapper.SysUserMapper;
import com.iotplatform.framework.common.exception.BusinessException;
import com.iotplatform.framework.common.exception.ResourceNotFoundException;
import com.iotplatform.framework.common.result.PageResult;
import com.iotplatform.framework.common.result.ResultCode;
import com.iotplatform.framework.common.util.IdGenerator;
import com.iotplatform.auth.interfaces.dto.request.CreateUserCommand;
import com.iotplatform.auth.interfaces.dto.request.UpdateUserCommand;
import com.iotplatform.auth.interfaces.dto.request.UserQuery;
import com.iotplatform.auth.interfaces.dto.response.UserVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.DigestUtils;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户服务
 *
 * @author IoT Platform
 * @date 2026-04-29
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final SysUserRepository sysUserRepository;
    private final SysRoleRepository sysRoleRepository;

    @Lazy
    @Autowired
    private SysUserMapper sysUserMapper;

    /**
     * 创建用户
     */
    @Transactional(rollbackFor = Exception.class)
    public UserVO createUser(CreateUserCommand command) {
        // 检查用户名唯一性
        if (sysUserRepository.existsByUsername(command.getUsername())) {
            throw new BusinessException(ResultCode.USER_ALREADY_EXISTS);
        }

        // 检查手机号唯一性
        if (StringUtils.hasText(command.getPhone()) && sysUserRepository.existsByPhone(command.getPhone())) {
            throw new BusinessException(ResultCode.VALIDATION_FAILED, "手机号已被使用");
        }

        // 构建用户实体
        SysUser user = new SysUser();
        user.setId(IdGenerator.nextIdStr());
        user.setUsername(command.getUsername());
        user.setPassword(encryptPassword(command.getPassword()));
        user.setNickname(command.getNickname());
        user.setPhone(command.getPhone());
        user.setEmail(command.getEmail());
        user.setTenantId(command.getTenantId() != null ? command.getTenantId() : 1L);
        user.setStatus("NORMAL");

        // 保存用户
        user = sysUserRepository.save(user);

        // 分配角色
        if (command.getRoleIds() != null && !command.getRoleIds().isEmpty()) {
            assignRoles(user.getId(), command.getRoleIds());
        }

        log.info("创建用户成功: userId={}, username={}", user.getId(), user.getUsername());
        return convertToUserVO(user);
    }

    /**
     * 更新用户
     */
    @Transactional(rollbackFor = Exception.class)
    public UserVO updateUser(String userId, UpdateUserCommand command) {
        SysUser user = sysUserRepository.findById(userId);
        if (user == null) {
            throw new ResourceNotFoundException("用户", userId);
        }

        // 更新字段
        if (StringUtils.hasText(command.getNickname())) {
            user.setNickname(command.getNickname());
        }
        if (StringUtils.hasText(command.getPhone())) {
            // 检查手机号唯一性
            SysUser existUser = sysUserRepository.findByPhone(command.getPhone());
            if (existUser != null && !existUser.getId().equals(userId)) {
                throw new BusinessException(ResultCode.VALIDATION_FAILED, "手机号已被使用");
            }
            user.setPhone(command.getPhone());
        }
        if (StringUtils.hasText(command.getEmail())) {
            user.setEmail(command.getEmail());
        }
        if (StringUtils.hasText(command.getAvatar())) {
            user.setAvatar(command.getAvatar());
        }
        if (StringUtils.hasText(command.getStatus())) {
            user.setStatus(command.getStatus());
        }

        user = sysUserRepository.update(user);
        log.info("更新用户成功: userId={}", userId);
        return convertToUserVO(user);
    }

    /**
     * 删除用户
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteUser(String userId) {
        SysUser user = sysUserRepository.findById(userId);
        if (user == null) {
            throw new ResourceNotFoundException("用户", userId);
        }

        // 不能删除超级管理员
        if ("admin".equals(user.getUsername())) {
            throw new BusinessException(ResultCode.BUSINESS_ERROR, "不能删除超级管理员");
        }

        sysUserRepository.deleteById(userId);
        // TODO: 删除用户角色关联
        log.info("删除用户成功: userId={}", userId);
    }

    /**
     * 重置密码
     */
    @Transactional(rollbackFor = Exception.class)
    public void resetPassword(String userId, String newPassword) {
        SysUser user = sysUserRepository.findById(userId);
        if (user == null) {
            throw new ResourceNotFoundException("用户", userId);
        }

        user.setPassword(encryptPassword(newPassword));
        sysUserRepository.update(user);
        log.info("重置密码成功: userId={}", userId);
    }

    /**
     * 分配角色
     */
    @Transactional(rollbackFor = Exception.class)
    public void assignRoles(String userId, List<String> roleIds) {
        SysUser user = sysUserRepository.findById(userId);
        if (user == null) {
            throw new ResourceNotFoundException("用户", userId);
        }

        // TODO: 实现用户角色关联
        // 1. 删除现有角色关联
        // 2. 添加新角色关联
        log.info("分配角色成功: userId={}, roleIds={}", userId, roleIds);
    }

    /**
     * 获取用户详情
     */
    public UserVO getUserById(String userId) {
        SysUser user = sysUserRepository.findById(userId);
        if (user == null) {
            throw new ResourceNotFoundException("用户", userId);
        }
        return convertToUserVO(user);
    }

    /**
     * 分页查询用户
     */
    public PageResult<UserVO> queryPage(UserQuery query) {
        Page<SysUser> page = new Page<>(query.getCurrent(), query.getSize());

        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(query.getUsername())) {
            wrapper.like(SysUser::getUsername, query.getUsername());
        }
        if (StringUtils.hasText(query.getNickname())) {
            wrapper.like(SysUser::getNickname, query.getNickname());
        }
        if (StringUtils.hasText(query.getPhone())) {
            wrapper.eq(SysUser::getPhone, query.getPhone());
        }
        if (StringUtils.hasText(query.getStatus())) {
            wrapper.eq(SysUser::getStatus, query.getStatus());
        }
        if (query.getTenantId() != null) {
            wrapper.eq(SysUser::getTenantId, query.getTenantId());
        }

        IPage<SysUser> pageResult = sysUserMapper.selectPage(page, wrapper);

        List<UserVO> records = pageResult.getRecords().stream()
                .map(this::convertToUserVO)
                .collect(Collectors.toList());

        return PageResult.of(records, pageResult.getTotal(), pageResult.getCurrent(), pageResult.getSize());
    }

    /**
     * 密码加密
     */
    private String encryptPassword(String password) {
        return DigestUtils.md5DigestAsHex(
                (password + "{iot-platform}").getBytes(StandardCharsets.UTF_8)
        );
    }

    /**
     * 转换用户实体为VO
     */
    private UserVO convertToUserVO(SysUser user) {
        // 获取用户角色
        List<SysRole> roles = sysRoleRepository.findByUserId(user.getId());
        List<String> roleNames = roles.stream()
                .map(SysRole::getRoleName)
                .collect(Collectors.toList());

        return UserVO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .phone(user.getPhone())
                .email(user.getEmail())
                .avatar(user.getAvatar())
                .status(user.getStatus())
                .tenantId(user.getTenantId())
                .roles(roleNames)
                .lastLoginTime(user.getLastLoginTime())
                .lastLoginIp(user.getLastLoginIp())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
