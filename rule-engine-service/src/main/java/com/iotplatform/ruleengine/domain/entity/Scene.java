package com.iotplatform.ruleengine.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 场景联动实体
 * <p>
 * 触发条件 / 生效条件 / 执行动作 以 JSON 列存储，由 {@link JacksonTypeHandler} 自动序列化。
 *
 * @author IoT Platform
 */
@Data
@TableName(value = "scene", autoResultMap = true)
public class Scene {

    /** 主键ID */
    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    /** 场景名称 */
    private String sceneName;

    /** 场景描述 */
    private String sceneDesc;

    /** 场景类型：AUTO(自动) / MANUAL(一键执行) */
    private String sceneType;

    /** 触发满足关系：ALL(全部满足) / ANY(任一满足) */
    private String matchType;

    /** 触发条件（IF） */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<SceneTrigger> triggers;

    /** 生效条件（WHILE） */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<SceneCondition> conditions;

    /** 执行动作（THEN） */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<SceneAction> actions;

    /** 是否启用 */
    private Boolean enabled;

    /** 租户ID */
    private Long tenantId;

    /** 创建时间 */
    private LocalDateTime createdTime;

    /** 更新时间 */
    private LocalDateTime updatedTime;

    /** 是否删除（0=未删除，1=已删除） */
    private Integer deleted;
}
