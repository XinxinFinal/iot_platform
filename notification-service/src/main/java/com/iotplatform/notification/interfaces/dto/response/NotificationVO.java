package com.iotplatform.notification.interfaces.dto.response;

import lombok.Data;

/**
 * 通知响应VO
 */
@Data
public class NotificationVO {

    private String id;

    private String title;

    private String content;

    private String message;

    private String type;

    private String category;

    private String level;

    private String recipient;

    private Long tenantId;

    private String deviceId;

    private String ruleId;

    private String status;

    private String readStatus;

    private String sourceType;

    private String sourceId;

    private String alarmStatus;

    private String triggerValue;

    private Integer retryCount;

    private String sendTime;

    private String errorMessage;

    private String createdTime;
}
