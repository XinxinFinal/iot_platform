package com.iotplatform.ruleengine.application.ai;

import lombok.Data;

import java.util.List;

/**
 * AI 结构化输出草稿。
 * <p>
 * 字段精简，仅承载 AI 解析结果；deviceName/unit 等展示字段由后端校验时回填。
 *
 * @author IoT Platform
 */
@Data
public class SceneAiDraft {

    /** 触发满足关系: ALL/ANY */
    private String matchType;

    private List<DraftItem> triggers;

    private List<DraftItem> actions;

    /** 无法映射到物模型的原始词，模型应放这里而非编造 */
    private List<String> unresolved;

    @Data
    public static class DraftItem {
        /** 物模型功能点标识 */
        private String identifier;
        /** 比较/赋值: > >= < <= == != (动作可省略，默认设值) */
        private String operator;
        /** 值（数值或枚举值） */
        private Object value;
    }
}
