package com.iotplatform.device.interfaces.dto.response;

import com.iotplatform.device.domain.enums.TopicType;
import lombok.Data;

/**
 * Topic配置响应DTO
 */
@Data
public class TopicConfigVO {

    /** Topic类型 */
    private TopicType type;

    /** Topic值（模板或实际值） */
    private String value;

    /** 是否已同步到本地 */
    private Boolean synced;
}