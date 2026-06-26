package com.iotplatform.ruleengine.domain.repository;

import com.iotplatform.ruleengine.domain.entity.Scene;

import java.util.List;

/**
 * 场景仓储接口
 *
 * @author IoT Platform
 */
public interface SceneRepository {

    /** 根据ID查询（未删除） */
    Scene findById(String id);

    /** 查询全部（未删除，按创建时间倒序） */
    List<Scene> findAll();

    /** 查询所有启用的场景（供执行引擎建索引） */
    List<Scene> findAllEnabled();

    /** 保存 */
    Scene save(Scene scene);

    /** 更新 */
    Scene update(Scene scene);

    /** 逻辑删除 */
    void deleteById(String id);
}
