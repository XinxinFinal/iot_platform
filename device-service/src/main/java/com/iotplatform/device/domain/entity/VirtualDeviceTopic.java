package com.iotplatform.device.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.iotplatform.device.domain.enums.TopicType;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 虚拟设备Topic配置
 */
@Data
@TableName("virtual_device_topic")
public class VirtualDeviceTopic {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 设备ID */
    private String deviceId;

    /** 产品ID */
    private String productId;

    /** Topic类型 */
    private TopicType topicType;

    /** 实际Topic值，{deviceId}已替换为具体值 */
    private String topicValue;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /** 更新时间 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}