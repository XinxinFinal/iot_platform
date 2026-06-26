package com.iotplatform.device.infrastructure.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.iotplatform.device.domain.entity.ThingModel;
import com.iotplatform.device.domain.repository.ThingModelRepository;
import com.iotplatform.device.infrastructure.mapper.ThingModelMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 物模型仓储实现
 */
@Repository
@RequiredArgsConstructor
public class ThingModelRepositoryImpl implements ThingModelRepository {

    private final ThingModelMapper thingModelMapper;

    @Override
    public Optional<ThingModel> findById(String id) {
        ThingModel thingModel = thingModelMapper.selectById(id);
        return Optional.ofNullable(thingModel);
    }

    @Override
    public List<ThingModel> findByProductId(String productId) {
        LambdaQueryWrapper<ThingModel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ThingModel::getProductId, productId)
                .orderByAsc(ThingModel::getType)
                .orderByAsc(ThingModel::getCreatedTime);
        return thingModelMapper.selectList(wrapper);
    }

    @Override
    public List<ThingModel> findByProductIdAndType(String productId, String type) {
        LambdaQueryWrapper<ThingModel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ThingModel::getProductId, productId)
                .eq(ThingModel::getType, type)
                .orderByAsc(ThingModel::getCreatedTime);
        return thingModelMapper.selectList(wrapper);
    }

    @Override
    public Optional<ThingModel> findByProductIdAndIdentifier(String productId, String identifier) {
        LambdaQueryWrapper<ThingModel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ThingModel::getProductId, productId)
                .eq(ThingModel::getIdentifier, identifier);
        ThingModel thingModel = thingModelMapper.selectOne(wrapper);
        return Optional.ofNullable(thingModel);
    }

    @Override
    public ThingModel save(ThingModel thingModel) {
        thingModelMapper.insert(thingModel);
        return thingModel;
    }

    @Override
    public void batchSave(List<ThingModel> thingModels) {
        for (ThingModel thingModel : thingModels) {
            thingModelMapper.insert(thingModel);
        }
    }

    @Override
    public ThingModel update(ThingModel thingModel) {
        thingModelMapper.updateById(thingModel);
        return thingModel;
    }

    @Override
    public void deleteById(String id) {
        thingModelMapper.deleteById(id);
    }

    @Override
    public void deleteByProductId(String productId) {
        LambdaQueryWrapper<ThingModel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ThingModel::getProductId, productId);
        thingModelMapper.delete(wrapper);
    }

    @Override
    public long countByProductId(String productId) {
        LambdaQueryWrapper<ThingModel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ThingModel::getProductId, productId);
        return thingModelMapper.selectCount(wrapper);
    }
}