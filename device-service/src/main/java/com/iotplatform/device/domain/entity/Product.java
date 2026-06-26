package com.iotplatform.device.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 产品实体
 */
@Data
@TableName("product")
public class Product implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 产品ID */
    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    /** 产品编码（唯一，自动生成） */
    private String productCode;

    /** ProductKey（阿里云 IoT 产品级标识，自动生成） */
    private String productKey;

    /** ProductSecret（产品级密钥，一型一密动态注册验签用，自动生成） */
    private String productSecret;

    /** 产品名称 */
    private String productName;

    /** 租户ID */
    private Long tenantId;

    /** 品类ID */
    private String categoryId;

    /** 型号 */
    private String model;

    /** 通讯协议 */
    private String protocol;

    /** 配网方式 */
    private String networkMode;

    /** 产品图片URL */
    private String imageUrl;

    /** 产品描述 */
    private String description;

    /** 状态：ENABLED/DISABLED */
    private String status;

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