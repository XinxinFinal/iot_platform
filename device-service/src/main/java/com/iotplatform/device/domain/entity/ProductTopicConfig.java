package com.iotplatform.device.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.iotplatform.device.domain.enums.TopicType;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 产品Topic配置
 */
@Data
@TableName("product_topic_config")
public class ProductTopicConfig {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 产品ID */
    private String productId;

    /** Topic类型 */
    private TopicType topicType;

    /** Topic模板，{deviceId}为变量占位符 */
    private String template;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /** 更新时间 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}