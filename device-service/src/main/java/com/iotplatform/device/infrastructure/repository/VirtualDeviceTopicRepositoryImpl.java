package com.iotplatform.device.infrastructure.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.iotplatform.device.domain.entity.VirtualDeviceTopic;
import com.iotplatform.device.domain.enums.TopicType;
import com.iotplatform.device.domain.repository.VirtualDeviceTopicRepository;
import com.iotplatform.device.infrastructure.mapper.VirtualDeviceTopicMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 虚拟设备Topic配置 Repository实现
 */
@Repository
@RequiredArgsConstructor
public class VirtualDeviceTopicRepositoryImpl implements VirtualDeviceTopicRepository {

    private final VirtualDeviceTopicMapper mapper;

    @Override
    public List<VirtualDeviceTopic> findByDeviceId(String deviceId) {
        LambdaQueryWrapper<VirtualDeviceTopic> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(VirtualDeviceTopic::getDeviceId, deviceId);
        return mapper.selectList(wrapper);
    }

    @Override
    public VirtualDeviceTopic findByDeviceIdAndTopicType(String deviceId, TopicType topicType) {
        LambdaQueryWrapper<VirtualDeviceTopic> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(VirtualDeviceTopic::getDeviceId, deviceId)
                .eq(VirtualDeviceTopic::getTopicType, topicType);
        return mapper.selectOne(wrapper);
    }

    @Override
    public void save(VirtualDeviceTopic topic) {
        // 存在则更新，不存在则插入
        VirtualDeviceTopic existing = findByDeviceIdAndTopicType(topic.getDeviceId(), topic.getTopicType());
        if (existing != null) {
            topic.setId(existing.getId());
            mapper.updateById(topic);
        } else {
            mapper.insert(topic);
        }
    }

    @Override
    public void saveBatch(List<VirtualDeviceTopic> topics) {
        for (VirtualDeviceTopic topic : topics) {
            save(topic);
        }
    }

    @Override
    public void deleteByDeviceId(String deviceId) {
        LambdaQueryWrapper<VirtualDeviceTopic> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(VirtualDeviceTopic::getDeviceId, deviceId);
        mapper.delete(wrapper);
    }
}