package com.iotplatform.notification.interfaces.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 创建通知请求
 */
@Data
public class CreateNotificationCommand {

    @NotBlank(message = "通知标题不能为空")
    private String title;

    @NotBlank(message = "通知内容不能为空")
    private String content;

    /** 通知类型: SMS, EMAIL, PUSH, WEBSOCKET, IN_APP */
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

    /** 来源类型: SCENE, DEVICE, SYSTEM */
    private String sourceType;

    /** 来源ID */
    private String sourceId;

    /** 告警状态: ACTIVE, ACKED, RECOVERED */
    private String alarmStatus;

    /** 触发值 */
    private String triggerValue;
}
