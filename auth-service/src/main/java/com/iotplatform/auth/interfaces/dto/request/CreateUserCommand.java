package com.iotplatform.auth.interfaces.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 创建用户命令
 *
 * @author IoT Platform
 * @date 2026-04-29
 */
@Data
public class CreateUserCommand {

    @NotBlank(message = "用户名不能为空")
    @Size(min = 3, max = 50, message = "用户名长度必须在3-50个字符之间")
    private String username;

    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 100, message = "密码长度必须在6-100个字符之间")
    private String password;

    @NotBlank(message = "昵称不能为空")
    @Size(max = 50, message = "昵称长度不能超过50个字符")
    private String nickname;

    /** 手机号 */
    @Size(max = 20, message = "手机号长度不能超过20个字符")
    private String phone;

    /** 邮箱 */
    @Size(max = 100, message = "邮箱长度不能超过100个字符")
    private String email;

    /** 租户ID */
    private Long tenantId;

    /** 角色ID列表 */
    private java.util.List<String> roleIds;
}
