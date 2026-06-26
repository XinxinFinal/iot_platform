package com.iotplatform.device.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 产品品类实体
 */
@Data
@TableName("product_category")
public class ProductCategory implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 品类ID */
    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    /** 品类编码（唯一） */
    private String categoryCode;

    /** 品类名称 */
    private String categoryName;

    /** 父品类ID */
    private String parentId;

    /** 层级深度（1/2/3级） */
    private Integer level;

    /** 品类描述 */
    private String description;

    /** 图标URL */
    private String iconUrl;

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