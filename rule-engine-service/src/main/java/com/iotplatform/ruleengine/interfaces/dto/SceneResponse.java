package com.iotplatform.ruleengine.interfaces.dto;

import com.iotplatform.ruleengine.domain.entity.SceneAction;
import com.iotplatform.ruleengine.domain.entity.SceneCondition;
import com.iotplatform.ruleengine.domain.entity.SceneTrigger;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 场景响应
 *
 * @author IoT Platform
 */
@Data
@Builder
public class SceneResponse {

    private String id;
    private String sceneName;
    private String sceneDesc;
    private String sceneType;
    private String matchType;
    private List<SceneTrigger> triggers;
    private List<SceneCondition> conditions;
    private List<SceneAction> actions;
    private Boolean enabled;
    private Long tenantId;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
}
