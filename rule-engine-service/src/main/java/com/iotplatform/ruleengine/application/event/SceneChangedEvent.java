package com.iotplatform.ruleengine.application.event;

/**
 * 场景变更事件：场景增/删/改/启停后发布，供执行引擎重建触发索引。
 *
 * @author IoT Platform
 */
public class SceneChangedEvent {

    private final String sceneId;

    public SceneChangedEvent(String sceneId) {
        this.sceneId = sceneId;
    }

    public String getSceneId() {
        return sceneId;
    }
}
