-- 物模型标准功能模板表
CREATE TABLE IF NOT EXISTS `thing_model_template` (
    `id` VARCHAR(64) NOT NULL COMMENT '模板ID',
    `category` VARCHAR(32) NOT NULL COMMENT '分类：传感器/开关/通用/告警',
    `name` VARCHAR(128) NOT NULL COMMENT '模板名称',
    `identifier` VARCHAR(64) NOT NULL COMMENT '标识符',
    `data_type` VARCHAR(20) NOT NULL COMMENT '数据类型：int/float/string/bool',
    `type` VARCHAR(20) NOT NULL DEFAULT 'PROPERTY' COMMENT '物模型类型：PROPERTY/SERVICE/EVENT',
    `unit` VARCHAR(20) DEFAULT NULL COMMENT '单位',
    `min_value` DOUBLE DEFAULT NULL COMMENT '最小值',
    `max_value` DOUBLE DEFAULT NULL COMMENT '最大值',
    `step` DOUBLE DEFAULT NULL COMMENT '步长',
    `default_value` VARCHAR(128) DEFAULT NULL COMMENT '默认值',
    `description` VARCHAR(500) DEFAULT NULL COMMENT '描述',
    `is_fault` TINYINT(1) DEFAULT 0 COMMENT '是否故障事件',
    `sort_order` INT DEFAULT 0 COMMENT '排序',
    `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_category` (`category`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='物模型标准功能模板表';

-- 初始化标准功能模板数据
INSERT INTO `thing_model_template` (`id`, `category`, `name`, `identifier`, `data_type`, `type`, `unit`, `min_value`, `max_value`, `step`, `default_value`, `description`, `is_fault`, `sort_order`) VALUES
-- 传感器类
('tm_temp', '传感器', '温度传感器', 'temperature', 'int', 'PROPERTY', '℃', -40, 80, 1, '25', '温度传感器，测量范围-40~80℃', 0, 1),
('tm_humidity', '传感器', '湿度传感器', 'humidity', 'int', 'PROPERTY', '%', 0, 100, 1, '50', '湿度传感器，测量范围0~100%', 0, 2),
('tm_light', '传感器', '光照传感器', 'light', 'int', 'PROPERTY', 'lux', 0, 10000, 1, '500', '光照传感器，测量范围0~10000lux', 0, 3),
('tm_pm25', '传感器', 'PM2.5传感器', 'pm25', 'int', 'PROPERTY', 'μg/m³', 0, 500, 1, '50', 'PM2.5传感器，测量范围0~500μg/m³', 0, 4),
('tm_pressure', '传感器', '气压传感器', 'pressure', 'int', 'PROPERTY', 'Pa', 0, 110000, 100, '101325', '气压传感器', 0, 5),
('tm_battery', '传感器', '电池电量', 'battery', 'int', 'PROPERTY', '%', 0, 100, 1, '100', '电池电量，0~100%', 0, 6),

-- 开关类
('tm_switch', '开关', '开关', 'switch', 'bool', 'PROPERTY', NULL, NULL, NULL, NULL, 'false', '开关控制', 0, 10),
('tm_relay', '开关', '继电器', 'relay', 'bool', 'PROPERTY', NULL, NULL, NULL, NULL, 'false', '继电器控制', 0, 11),
('tm_lock', '开关', '门锁', 'lock', 'bool', 'PROPERTY', NULL, NULL, NULL, NULL, 'false', '门锁开关', 0, 12),

-- 通用类
('tm_percentage', '通用', '百分比', 'percentage', 'int', 'PROPERTY', '%', 0, 100, 1, '0', '百分比控制，0~100%', 0, 20),
('tm_voltage', '通用', '电压', 'voltage', 'float', 'PROPERTY', 'V', 0, 250, 0.1, '220', '电压监测', 0, 21),
('tm_current', '通用', '电流', 'current', 'float', 'PROPERTY', 'A', 0, 10, 0.1, '0', '电流监测', 0, 22),
('tm_power', '通用', '功率', 'power', 'float', 'PROPERTY', 'W', 0, 10000, 1, '0', '功率监测', 0, 23),
('tm_timer', '通用', '定时器', 'timer', 'int', 'PROPERTY', 's', 0, 86400, 1, '0', '定时秒数，最大24小时', 0, 24),

-- 告警类
('tm_fault_overheat', '告警', '温度过高告警', 'fault_overheat', 'string', 'EVENT', NULL, NULL, NULL, NULL, NULL, '设备温度超过80度触发', 1, 30),
('tm_fault_battery', '告警', '低电量告警', 'fault_battery', 'string', 'EVENT', NULL, NULL, NULL, NULL, NULL, '电池电量低于20%', 1, 31),
('tm_fault_offline', '告警', '设备离线告警', 'fault_offline', 'string', 'EVENT', NULL, NULL, NULL, NULL, NULL, '设备离线通知', 1, 32),
('tm_event_offline', '告警', '设备离线', 'event_offline', 'string', 'EVENT', NULL, NULL, NULL, NULL, NULL, '设备离线普通事件', 0, 33),
('tm_event_threshold', '告警', '阈值超限告警', 'event_threshold', 'string', 'EVENT', NULL, NULL, NULL, NULL, NULL, '数据超过设定阈值', 0, 34);
