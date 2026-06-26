package com.iotplatform.notification.domain.repository;

import lombok.Data;

/**
 * 通知查询条件
 */
@Data
public class NotificationQueryCriteria {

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
