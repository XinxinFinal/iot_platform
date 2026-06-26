package com.iotplatform.ruleengine.interfaces.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * AI 生成场景响应
 *
 * @author IoT Platform
 */
@Data
@Builder
public class SceneAiGenerateResponse {

    /** 草稿，可直接回填编辑器 */
    private SceneRequest draft;

    /** 整体是否可用（至少有一条有效触发与动作） */
    private boolean valid;

    /** 校验降级项（非致命提示） */
    private List<String> warnings;

    /** 未能映射的词，前端高亮提示用户手动补 */
    private List<String> unresolved;

    /** 本次使用的模型，便于排查 */
    private String rawModel;
}
