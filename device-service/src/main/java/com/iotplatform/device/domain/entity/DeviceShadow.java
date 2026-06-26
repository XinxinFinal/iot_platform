package com.iotplatform.device.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;


import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 设备影子实体
 */
@Data
@TableName("device_shadow")
public class DeviceShadow implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 影子ID */
    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    /** 设备ID */
    private String deviceId;

    /** 期望值（JSON） */
    private String desired;

    /** 报告值（JSON） */
    private String reported;

    /** 版本号 */
    private Long version;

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
