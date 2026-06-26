package com.iotplatform.ruleengine.infrastructure.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.iotplatform.ruleengine.domain.entity.SceneLog;
import com.iotplatform.ruleengine.domain.repository.SceneLogRepository;
import com.iotplatform.ruleengine.infrastructure.mapper.SceneLogMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 场景日志仓储实现
 *
 * @author IoT Platform
 */
@Slf4j
@Repository
@RequiredArgsConstructor
public class SceneLogRepositoryImpl implements SceneLogRepository {

    private final SceneLogMapper sceneLogMapper;

    @Override
    public void save(SceneLog sceneLog) {
        if (sceneLog.getCreatedTime() == null) {
            sceneLog.setCreatedTime(LocalDateTime.now());
        }
        sceneLogMapper.insert(sceneLog);
    }

    @Override
    public List<SceneLog> findRecentBySceneId(String sceneId, int limit) {
        LambdaQueryWrapper<SceneLog> wrapper = new LambdaQueryWrapper<SceneLog>()
                .eq(SceneLog::getSceneId, sceneId)
                .orderByDesc(SceneLog::getCreatedTime)
                .last("LIMIT " + Math.max(1, limit));
        return sceneLogMapper.selectList(wrapper);
    }
}
