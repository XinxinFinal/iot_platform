package com.iotplatform.device.domain.repository;

import com.iotplatform.device.domain.entity.ProductTopicConfig;

import java.util.List;

/**
 * 产品Topic配置 Repository
 */
public interface ProductTopicConfigRepository {

    /**
     * 根据产品ID获取Topic配置列表
     */
    List<ProductTopicConfig> findByProductId(String productId);

    /**
     * 保存产品Topic配置
     */
    void save(ProductTopicConfig config);

    /**
     * 批量保存
     */
    void saveBatch(List<ProductTopicConfig> configs);
}