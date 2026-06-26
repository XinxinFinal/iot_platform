package com.iotplatform.virtualdevice.infrastructure.protocol;

import lombok.Data;

/**
 * 设备影子状态
 */
@Data
public class ShadowState {
    /** 期望属性（JSON） */
    private String desired;

    /** 报告属性（JSON） */
    private String reported;
}