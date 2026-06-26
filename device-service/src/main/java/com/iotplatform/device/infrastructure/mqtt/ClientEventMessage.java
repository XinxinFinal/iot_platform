package com.iotplatform.device.infrastructure.mqtt;

import lombok.Data;

/**
 * EMQX 客户端上下线事件消息
 * 由 EMQX 规则引擎重发布到 iot/sys/client_event 主题，clientid 即 deviceId。
 */
@Data
public class ClientEventMessage {

    /** 客户端ID（即 deviceId） */
    private String clientid;

    /** 用户名 */
    private String username;

    /** 事件类型：client.connected / client.disconnected */
    private String event;
}
