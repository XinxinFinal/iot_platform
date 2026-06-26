package com.iotplatform.ruleengine.domain.repository;

import com.iotplatform.ruleengine.domain.entity.SceneLog;

import java.util.List;

/**
 * 场景日志仓储接口
 *
 * @author IoT Platform
 */
public interface SceneLogRepository {

    /** 保存日志 */
    void save(SceneLog log);

    /** 查询某场景最近的执行日志 */
    List<SceneLog> findRecentBySceneId(String sceneId, int limit);
}
