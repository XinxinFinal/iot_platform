-- 物模型扩展字段
-- enum_values: 枚举值（JSON格式）
-- data_transfer_type: 数据传输类型 (BOTH/UP_ONLY/DOWN_ONLY)
-- report_strategy: 上报策略 (ON_CHANGE/PERIOD/URGENT)
-- report_interval: 上报间隔（秒）
-- remark: 备注信息

ALTER TABLE thing_model
ADD COLUMN IF NOT EXISTS enum_values TEXT COMMENT '枚举值，JSON格式如:[{\"label\":\"开启\",\"value\":1},{\"label\":\"关闭\",\"value\":0}]';

ALTER TABLE thing_model
ADD COLUMN IF NOT EXISTS data_transfer_type VARCHAR(20) DEFAULT 'BOTH' COMMENT '数据传输类型: BOTH可下发可上报, UP_ONLY只可上报, DOWN_ONLY只下发';

ALTER TABLE thing_model
ADD COLUMN IF NOT EXISTS report_strategy VARCHAR(20) COMMENT '上报策略: ON_CHANGE变化上报, PERIOD定时上报, URGENT实时上报';

ALTER TABLE thing_model
ADD COLUMN IF NOT EXISTS report_interval INT DEFAULT 0 COMMENT '上报间隔(秒)，定时上报时使用';

ALTER TABLE thing_model
ADD COLUMN IF NOT EXISTS remark VARCHAR(255) COMMENT '备注信息';