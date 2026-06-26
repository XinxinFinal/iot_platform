package com.iotplatform.device.interfaces.dto.request;

import com.iotplatform.device.domain.enums.TopicType;
import lombok.Data;

import java.util.List;

/**
 * 同步Topic请求DTO
 */
@Data
public class SyncTopicRequest {

    /** 要同步的Topic类型列表 */
    private List<TopicType> topicTypes;
}