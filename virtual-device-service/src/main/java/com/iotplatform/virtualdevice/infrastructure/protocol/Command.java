package com.iotplatform.virtualdevice.infrastructure.protocol;

import lombok.Data;

/**
 * 命令
 */
@Data
public class Command {
    private String commandId;
    private String identifier;
    private String value;
    private Object params;
}