package com.iotplatform.device.interfaces.dto.response;

import com.iotplatform.device.domain.entity.DeviceSecret;
import lombok.Data;

/**
 * 设备密钥信息VO（列表展示用，不含敏感数据脱敏处理）
 */
@Data
public class DeviceSecretInfoVO {

    private String deviceId;
    private String productKey;
    private String deviceName;

    /** DeviceSecret（前端自行脱敏展示） */
    private String deviceSecret;

    public static DeviceSecretInfoVO from(DeviceSecret s) {
        DeviceSecretInfoVO vo = new DeviceSecretInfoVO();
        vo.setDeviceId(s.getDeviceId());
        vo.setProductKey(s.getProductKey());
        vo.setDeviceName(s.getDeviceName());
        vo.setDeviceSecret(s.getDeviceSecret());
        return vo;
    }
}
