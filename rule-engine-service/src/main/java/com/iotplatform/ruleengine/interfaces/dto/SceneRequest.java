package com.iotplatform.ruleengine.interfaces.dto;

import com.iotplatform.ruleengine.domain.entity.SceneAction;
import com.iotplatform.ruleengine.domain.entity.SceneCondition;
import com.iotplatform.ruleengine.domain.entity.SceneTrigger;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

/**
 * 场景创建/更新请求
 *
 * @author IoT Platform
 */
@Data
public class SceneRequest {

    @NotBlank(message = "场景名称不能为空")
    private String sceneName;

    private String sceneDesc;

    /** AUTO / MANUAL */
    private String sceneType;

    /** ALL / ANY */
    private String matchType;

    private List<SceneTrigger> triggers;

    private List<SceneCondition> conditions;

    private List<SceneAction> actions;

    private Boolean enabled;

    private Long tenantId;
}
