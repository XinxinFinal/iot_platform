package com.iotplatform.device.infrastructure.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.iotplatform.device.domain.entity.ProductTopicConfig;
import com.iotplatform.device.domain.repository.ProductTopicConfigRepository;
import com.iotplatform.device.infrastructure.mapper.ProductTopicConfigMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 产品Topic配置 Repository实现
 */
@Repository
@RequiredArgsConstructor
public class ProductTopicConfigRepositoryImpl implements ProductTopicConfigRepository {

    private final ProductTopicConfigMapper mapper;

    @Override
    public List<ProductTopicConfig> findByProductId(String productId) {
        LambdaQueryWrapper<ProductTopicConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProductTopicConfig::getProductId, productId);
        return mapper.selectList(wrapper);
    }

    @Override
    public void save(ProductTopicConfig config) {
        mapper.insert(config);
    }

    @Override
    public void saveBatch(List<ProductTopicConfig> configs) {
        for (ProductTopicConfig config : configs) {
            mapper.insert(config);
        }
    }
}