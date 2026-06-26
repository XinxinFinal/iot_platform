package com.iotplatform.device.domain.repository;

import com.iotplatform.device.domain.entity.ThingModel;

import java.util.List;
import java.util.Optional;

/**
 * 物模型仓储接口
 */
public interface ThingModelRepository {

    /**
     * 根据ID查询
     */
    Optional<ThingModel> findById(String id);

    /**
     * 根据产品ID查询所有物模型
     */
    List<ThingModel> findByProductId(String productId);

    /**
     * 根据产品ID和类型查询物模型
     */
    List<ThingModel> findByProductIdAndType(String productId, String type);

    /**
     * 根据产品ID和标识符查询
     */
    Optional<ThingModel> findByProductIdAndIdentifier(String productId, String identifier);

    /**
     * 保存物模型
     */
    ThingModel save(ThingModel thingModel);

    /**
     * 批量保存物模型
     */
    void batchSave(List<ThingModel> thingModels);

    /**
     * 更新物模型
     */
    ThingModel update(ThingModel thingModel);

    /**
     * 删除物模型
     */
    void deleteById(String id);

    /**
     * 删除产品下所有物模型
     */
    void deleteByProductId(String productId);

    /**
     * 统计产品下物模型数量
     */
    long countByProductId(String productId);
}