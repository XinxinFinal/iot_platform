package com.iotplatform.notification.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 通知实体
 */
@Data
@TableName("notification")
public class Notification implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 通知ID */
    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    /** 通知标题 */
    private String title;

    /** 通知内容 */
    private String content;

    /** 通知类型: SMS, EMAIL, PUSH, WEBSOCKET */
    private String type;

    /** 消息类别: NOTICE, ALARM, SYSTEM */
    private String category;

    /** 消息级别: INFO, WARNING, ERROR, CRITICAL */
    private String level;

    /** 接收人 */
    private String recipient;

    /** 租户ID */
    private Long tenantId;

    /** 关联设备ID */
    private String deviceId;

    /** 关联规则ID */
    private String ruleId;

    /** 发送状态: PENDING, SENT, FAILED */
    private String status;

    /** 阅读状态: UNREAD, READ */
    private String readStatus;

    /** 来源类型: SCENE, DEVICE, SYSTEM */
    private String sourceType;

    /** 来源ID */
    private String sourceId;

    /** 告警状态: ACTIVE, ACKED, RECOVERED */
    private String alarmStatus;

    /** 触发值 */
    private String triggerValue;

    /** 重试次数 */
    private Integer retryCount;

    /** 发送时间 */
    private LocalDateTime sendTime;

    /** 错误消息 */
    private String errorMessage;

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
