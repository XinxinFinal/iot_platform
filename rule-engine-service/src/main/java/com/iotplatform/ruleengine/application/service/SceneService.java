package com.iotplatform.ruleengine.application.service;

import com.iotplatform.framework.common.exception.ResourceNotFoundException;
import com.iotplatform.framework.common.util.IdGenerator;
import com.iotplatform.ruleengine.application.event.SceneChangedEvent;
import com.iotplatform.ruleengine.domain.entity.Scene;
import com.iotplatform.ruleengine.domain.entity.SceneLog;
import com.iotplatform.ruleengine.domain.repository.SceneLogRepository;
import com.iotplatform.ruleengine.domain.repository.SceneRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 场景联动服务（CRUD + 启停 + 日志）
 *
 * @author IoT Platform
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SceneService {

    private final SceneRepository sceneRepository;
    private final SceneLogRepository sceneLogRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional(rollbackFor = Exception.class)
    public Scene createScene(Scene scene) {
        scene.setId(IdGenerator.nextIdStr());
        if (scene.getSceneType() == null) {
            scene.setSceneType("AUTO");
        }
        if (scene.getMatchType() == null) {
            scene.setMatchType("ALL");
        }
        if (scene.getEnabled() == null) {
            scene.setEnabled(true);
        }
        if (scene.getTenantId() == null) {
            scene.setTenantId(1L);
        }
        Scene saved = sceneRepository.save(scene);
        publishChanged(saved.getId());
        return saved;
    }

    @Transactional(rollbackFor = Exception.class)
    public Scene updateScene(String id, Scene scene) {
        Scene existing = sceneRepository.findById(id);
        if (existing == null) {
            throw new ResourceNotFoundException("场景", id);
        }
        existing.setSceneName(scene.getSceneName());
        existing.setSceneDesc(scene.getSceneDesc());
        if (scene.getSceneType() != null) {
            existing.setSceneType(scene.getSceneType());
        }
        if (scene.getMatchType() != null) {
            existing.setMatchType(scene.getMatchType());
        }
        existing.setTriggers(scene.getTriggers());
        existing.setConditions(scene.getConditions());
        existing.setActions(scene.getActions());
        if (scene.getEnabled() != null) {
            existing.setEnabled(scene.getEnabled());
        }
        Scene updated = sceneRepository.update(existing);
        publishChanged(id);
        return updated;
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteScene(String id) {
        Scene scene = sceneRepository.findById(id);
        if (scene == null) {
            throw new ResourceNotFoundException("场景", id);
        }
        sceneRepository.deleteById(id);
        publishChanged(id);
    }

    public Scene getSceneById(String id) {
        Scene scene = sceneRepository.findById(id);
        if (scene == null) {
            throw new ResourceNotFoundException("场景", id);
        }
        return scene;
    }

    public List<Scene> getAllScenes() {
        return sceneRepository.findAll();
    }

    @Transactional(rollbackFor = Exception.class)
    public Scene updateStatus(String id, Boolean enabled) {
        Scene scene = sceneRepository.findById(id);
        if (scene == null) {
            throw new ResourceNotFoundException("场景", id);
        }
        scene.setEnabled(enabled);
        Scene updated = sceneRepository.update(scene);
        publishChanged(id);
        return updated;
    }

    public List<SceneLog> getLogs(String sceneId, int limit) {
        return sceneLogRepository.findRecentBySceneId(sceneId, limit);
    }

    private void publishChanged(String sceneId) {
        eventPublisher.publishEvent(new SceneChangedEvent(sceneId));
    }
}
