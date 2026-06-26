package com.iotplatform.ruleengine.interfaces.controller;

import com.iotplatform.framework.common.result.Result;
import com.iotplatform.ruleengine.application.service.SceneExecutor;
import com.iotplatform.ruleengine.application.service.SceneService;
import com.iotplatform.ruleengine.domain.entity.Scene;
import com.iotplatform.ruleengine.domain.entity.SceneLog;
import com.iotplatform.ruleengine.interfaces.dto.SceneRequest;
import com.iotplatform.ruleengine.interfaces.dto.SceneResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 场景联动控制器
 *
 * @author IoT Platform
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/scenes")
@RequiredArgsConstructor
public class SceneController {

    private final SceneService sceneService;
    private final SceneExecutor sceneExecutor;

    /** 创建场景 */
    @PostMapping
    public Result<SceneResponse> create(@Valid @RequestBody SceneRequest request) {
        Scene created = sceneService.createScene(convertToEntity(request));
        return Result.success(convertToResponse(created));
    }

    /** 更新场景 */
    @PutMapping("/{id}")
    public Result<SceneResponse> update(@PathVariable("id") String id,
                                        @Valid @RequestBody SceneRequest request) {
        Scene updated = sceneService.updateScene(id, convertToEntity(request));
        return Result.success(convertToResponse(updated));
    }

    /** 删除场景 */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable("id") String id) {
        sceneService.deleteScene(id);
        return Result.success();
    }

    /** 场景详情 */
    @GetMapping("/{id}")
    public Result<SceneResponse> get(@PathVariable("id") String id) {
        return Result.success(convertToResponse(sceneService.getSceneById(id)));
    }

    /** 场景列表 */
    @GetMapping
    public Result<List<SceneResponse>> list() {
        List<SceneResponse> list = sceneService.getAllScenes().stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
        return Result.success(list);
    }

    /** 启用/停用 */
    @PatchMapping("/{id}/status")
    public Result<SceneResponse> updateStatus(@PathVariable("id") String id,
                                              @RequestParam("enabled") Boolean enabled) {
        return Result.success(convertToResponse(sceneService.updateStatus(id, enabled)));
    }

    /** 手动执行/测试场景 */
    @PostMapping("/{id}/execute")
    public Result<Void> execute(@PathVariable("id") String id) {
        sceneExecutor.executeManually(id);
        return Result.success();
    }

    /** 执行日志 */
    @GetMapping("/{id}/logs")
    public Result<List<SceneLog>> logs(@PathVariable("id") String id,
                                       @RequestParam(value = "limit", defaultValue = "50") int limit) {
        return Result.success(sceneService.getLogs(id, limit));
    }

    private Scene convertToEntity(SceneRequest request) {
        Scene scene = new Scene();
        scene.setSceneName(request.getSceneName());
        scene.setSceneDesc(request.getSceneDesc());
        scene.setSceneType(request.getSceneType());
        scene.setMatchType(request.getMatchType());
        scene.setTriggers(request.getTriggers());
        scene.setConditions(request.getConditions());
        scene.setActions(request.getActions());
        scene.setEnabled(request.getEnabled());
        scene.setTenantId(request.getTenantId());
        return scene;
    }

    private SceneResponse convertToResponse(Scene scene) {
        return SceneResponse.builder()
                .id(scene.getId())
                .sceneName(scene.getSceneName())
                .sceneDesc(scene.getSceneDesc())
                .sceneType(scene.getSceneType())
                .matchType(scene.getMatchType())
                .triggers(scene.getTriggers())
                .conditions(scene.getConditions())
                .actions(scene.getActions())
                .enabled(scene.getEnabled())
                .tenantId(scene.getTenantId())
                .createdTime(scene.getCreatedTime())
                .updatedTime(scene.getUpdatedTime())
                .build();
    }
}
