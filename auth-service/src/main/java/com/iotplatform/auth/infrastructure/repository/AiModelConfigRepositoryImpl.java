package com.iotplatform.auth.infrastructure.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.iotplatform.auth.domain.entity.AiModelConfig;
import com.iotplatform.auth.domain.repository.AiModelConfigRepository;
import com.iotplatform.auth.infrastructure.mapper.AiModelConfigMapper;
import com.iotplatform.framework.common.util.IdGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * AI 模型配置仓储实现
 *
 * @author IoT Platform
 */
@Repository
@RequiredArgsConstructor
public class AiModelConfigRepositoryImpl implements AiModelConfigRepository {

    private final AiModelConfigMapper mapper;

    @Override
    public AiModelConfig findById(Long id) {
        return mapper.selectById(id);
    }

    @Override
    public List<AiModelConfig> findAll() {
        return mapper.selectList(new LambdaQueryWrapper<AiModelConfig>()
                .orderByDesc(AiModelConfig::getCreatedTime));
    }

    @Override
    public AiModelConfig findEnabled() {
        return findEnabledByType("CHAT");
    }

    @Override
    public AiModelConfig findEnabledByType(String modelType) {
        return mapper.selectOne(new LambdaQueryWrapper<AiModelConfig>()
                .eq(AiModelConfig::getEnabled, true)
                .eq(AiModelConfig::getModelType, modelType)
                .last("LIMIT 1"));
    }

    @Override
    public AiModelConfig save(AiModelConfig config) {
        if (config.getId() == null) {
            config.setId(IdGenerator.nextId());
        }
        mapper.insert(config);
        return config;
    }

    @Override
    public AiModelConfig update(AiModelConfig config) {
        mapper.updateById(config);
        return config;
    }

    @Override
    public void deleteById(Long id) {
        mapper.deleteById(id);
    }

    @Override
    public void disableAll() {
        disableAllByType("CHAT");
    }

    @Override
    public void disableAllByType(String modelType) {
        mapper.update(null, new LambdaUpdateWrapper<AiModelConfig>()
                .eq(AiModelConfig::getEnabled, true)
                .eq(AiModelConfig::getModelType, modelType)
                .set(AiModelConfig::getEnabled, false));
    }

    @Override
    public void enableById(Long id) {
        mapper.update(null, new LambdaUpdateWrapper<AiModelConfig>()
                .eq(AiModelConfig::getId, id)
                .set(AiModelConfig::getEnabled, true));
    }
}
