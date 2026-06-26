package com.iotplatform.auth.interfaces.dto.request;

import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 更新用户命令
 *
 * @author IoT Platform
 * @date 2026-04-29
 */
@Data
public class UpdateUserCommand {

    @Size(max = 50, message = "昵称长度不能超过50个字符")
    private String nickname;

    /** 手机号 */
    @Size(max = 20, message = "手机号长度不能超过20个字符")
    private String phone;

    /** 邮箱 */
    @Size(max = 100, message = "邮箱长度不能超过100个字符")
    private String email;

    /** 头像URL */
    @Size(max = 255, message = "头像URL长度不能超过255个字符")
    private String avatar;

    /** 状态 */
    private String status;
}
