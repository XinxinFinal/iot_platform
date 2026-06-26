package com.iotplatform.ruleengine.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 场景执行日志实体
 *
 * @author IoT Platform
 */
@Data
@TableName("scene_log")
public class SceneLog {

    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    /** 场景ID */
    private String sceneId;

    /** 场景名称（冗余） */
    private String sceneName;

    /** 触发来源：DEVICE / MANUAL / SCHEDULE */
    private String triggerSource;

    /** 触发设备ID */
    private String deviceId;

    /** 触发数据（JSON） */
    private String dataJson;

    /** 执行结果：success / failed / skipped */
    private String result;

    /** 执行消息 */
    private String message;

    /** 执行时间 */
    private LocalDateTime executeTime;

    /** 记录时间 */
    private LocalDateTime createdTime;
}
