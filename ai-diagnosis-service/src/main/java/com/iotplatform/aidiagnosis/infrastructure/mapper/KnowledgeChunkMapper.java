package com.iotplatform.aidiagnosis.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.iotplatform.aidiagnosis.domain.entity.KnowledgeChunk;
import org.apache.ibatis.annotations.Mapper;

/**
 * 知识切片 Mapper
 *
 * @author IoT Platform
 */
@Mapper
public interface KnowledgeChunkMapper extends BaseMapper<KnowledgeChunk> {
}
