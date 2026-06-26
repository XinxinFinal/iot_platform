package com.iotplatform.device.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 设备实体
 */
@Data
@TableName("device")
public class Device implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 设备ID */
    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    /** 设备名称 */
    private String deviceName;

    /** 设备编码（唯一标识） */
    private String deviceCode;

    /** 设备序列号（出厂烧录，区别于业务编码 deviceCode） */
    private String sn;

    /** 产品ID */
    private String productId;

    /** 租户ID */
    private Long tenantId;

    /** 用户ID（绑定用户） */
    private Long userId;

    /** 设备状态：ONLINE=在线，OFFLINE=离线，INACTIVE=未激活 */
    private String status;

    /** 设备类型：DIRECT=直连，GATEWAY=网关子设备 */
    private String deviceType;

    /** 连接协议：MQTT，HTTP，COAP */
    private String protocol;

    /** 最后在线时间 */
    private LocalDateTime lastOnlineTime;

    /** 设备描述 */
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

    /** 是否虚拟设备（默认 false） */
    @TableField(fill = FieldFill.INSERT)
    private Boolean isVirtual = false;

    /** 虚拟设备配置（JSON，模拟策略等） */
    private String virtualConfig;

    /** authKey（出厂烧录的设备身份密钥） */
    private String authKey;
}
