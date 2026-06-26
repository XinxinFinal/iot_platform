package com.iotplatform.auth.domain.repository;

import com.iotplatform.auth.domain.entity.AiModelConfig;

import java.util.List;

/**
 * AI 模型配置仓储接口
 *
 * @author IoT Platform
 */
public interface AiModelConfigRepository {

    AiModelConfig findById(Long id);

    List<AiModelConfig> findAll();

    /** 查询当前启用的配置（全局唯一），无则返回 null */
    AiModelConfig findEnabled();

    /** 查询指定类型当前启用的配置，无则返回 null */
    AiModelConfig findEnabledByType(String modelType);

    AiModelConfig save(AiModelConfig config);

    AiModelConfig update(AiModelConfig config);

    void deleteById(Long id);

    /** 关闭所有启用状态（启用互斥用） */
    void disableAll();

    /** 关闭指定类型所有启用状态（启用互斥用） */
    void disableAllByType(String modelType);

    /** 启用指定配置 */
    void enableById(Long id);
}
