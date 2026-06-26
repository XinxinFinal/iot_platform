package com.iotplatform.device.domain.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 设备密钥实体（阿里云 IoT 三要素 · 一机一密）
 * 设备创建时生成 deviceSecret 并落库
 */
@Data
@TableName("device_secret")
public class DeviceSecret implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    /** 设备ID */
    private String deviceId;

    /** 产品ID */
    private String productId;

    /** ProductKey（产品级标识） */
    private String productKey;

    /** DeviceName（产品内唯一，=deviceCode） */
    private String deviceName;

    /** DeviceSecret（设备级对称密钥，签名核心凭证） */
    private String deviceSecret;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
