package com.iotplatform.foundation.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 租户实体
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("sys_tenant")
public class Tenant {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 租户编码 */
    private String tenantCode;

    /** 租户名称 */
    private String tenantName;

    /** 联系人 */
    private String contactName;

    /** 联系电话 */
    private String contactPhone;

    /** 联系邮箱 */
    private String contactEmail;

    /** 状态 0-禁用 1-启用 */
    private Integer status;

    /** 过期时间 */
    private LocalDateTime expireTime;

    /** 租户等级/套餐 */
    private String packageLevel;

    /** 最大用户数 */
    private Integer maxUsers;

    /** 描述 */
    private String description;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdTime;

    /** 更新时间 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;

    /** 删除标记 */
    @TableLogic
    private Integer deleted;
}