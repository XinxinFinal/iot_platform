package com.iotplatform.ruleengine.infrastructure.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.iotplatform.ruleengine.domain.entity.Scene;
import com.iotplatform.ruleengine.domain.repository.SceneRepository;
import com.iotplatform.ruleengine.infrastructure.mapper.SceneMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 场景仓储实现
 *
 * @author IoT Platform
 */
@Slf4j
@Repository
@RequiredArgsConstructor
public class SceneRepositoryImpl implements SceneRepository {

    private final SceneMapper sceneMapper;

    @Override
    public Scene findById(String id) {
        Scene scene = sceneMapper.selectById(id);
        return (scene != null && Integer.valueOf(0).equals(scene.getDeleted())) ? scene : null;
    }

    @Override
    public List<Scene> findAll() {
        LambdaQueryWrapper<Scene> wrapper = new LambdaQueryWrapper<Scene>()
                .eq(Scene::getDeleted, 0)
                .orderByDesc(Scene::getCreatedTime);
        return sceneMapper.selectList(wrapper);
    }

    @Override
    public List<Scene> findAllEnabled() {
        LambdaQueryWrapper<Scene> wrapper = new LambdaQueryWrapper<Scene>()
                .eq(Scene::getDeleted, 0)
                .eq(Scene::getEnabled, true);
        return sceneMapper.selectList(wrapper);
    }

    @Override
    public Scene save(Scene scene) {
        scene.setCreatedTime(LocalDateTime.now());
        scene.setUpdatedTime(LocalDateTime.now());
        scene.setDeleted(0);
        sceneMapper.insert(scene);
        log.info("保存场景: id={}, sceneName={}", scene.getId(), scene.getSceneName());
        return scene;
    }

    @Override
    public Scene update(Scene scene) {
        scene.setUpdatedTime(LocalDateTime.now());
        sceneMapper.updateById(scene);
        log.info("更新场景: id={}, sceneName={}", scene.getId(), scene.getSceneName());
        return scene;
    }

    @Override
    public void deleteById(String id) {
        Scene scene = sceneMapper.selectById(id);
        if (scene != null) {
            scene.setDeleted(1);
            scene.setUpdatedTime(LocalDateTime.now());
            sceneMapper.updateById(scene);
            log.info("删除场景: id={}", id);
        }
    }
}
