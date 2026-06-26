package com.iotplatform.device.domain.repository;

import com.iotplatform.device.domain.entity.VirtualDeviceTopic;
import com.iotplatform.device.domain.enums.TopicType;

import java.util.List;

/**
 * 虚拟设备Topic配置 Repository
 */
public interface VirtualDeviceTopicRepository {

    /**
     * 根据设备ID获取Topic配置列表
     */
    List<VirtualDeviceTopic> findByDeviceId(String deviceId);

    /**
     * 根据设备ID和Topic类型获取
     */
    VirtualDeviceTopic findByDeviceIdAndTopicType(String deviceId, TopicType topicType);

    /**
     * 保存
     */
    void save(VirtualDeviceTopic topic);

    /**
     * 批量保存
     */
    void saveBatch(List<VirtualDeviceTopic> topics);

    /**
     * 根据设备ID删除
     */
    void deleteByDeviceId(String deviceId);
}