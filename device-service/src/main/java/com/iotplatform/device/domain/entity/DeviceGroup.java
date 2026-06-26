package com.iotplatform.device.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 设备分组实体
 */
@Data
@TableName("device_group")
public class DeviceGroup implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 分组ID */
    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    /** 分组名称 */
    private String groupName;

    /** 分组编码 */
    private String groupCode;

    /** 父分组ID */
    private String parentId;

    /** 租户ID */
    private Long tenantId;

    /** 排序 */
    private Integer sortOrder;

    /** 分组描述 */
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
