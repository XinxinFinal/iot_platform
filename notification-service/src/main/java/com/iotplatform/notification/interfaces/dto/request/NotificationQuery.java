package com.iotplatform.notification.interfaces.dto.request;

import lombok.Data;

/**
 * 通知查询请求
 */
@Data
public class NotificationQuery {

    private Long tenantId;

    private String deviceId;

    private String status;

    private String type;

    private String category;

    private String level;

    private String readStatus;

    private Integer current = 1;

    private Integer size = 10;
}
