-- =============================================
-- 产品默认Topic模板初始化数据
-- 注意: ID使用雪花算法生成的数字 (BIGINT类型)
-- =============================================

-- 通用Topic模板（可用于任何产品）
-- 注意：{productId} 和 {deviceId} 是占位符，设备接入时会动态替换

-- 插入通用Topic模板（租户ID为1的产品使用）
INSERT INTO product_topic_config (id, product_id, topic_type, template, created_at, updated_at) VALUES
(7882938402834406, 'DEFAULT', 'PROPERTY_UP', '/device/{deviceId}/property/up', NOW(), NOW()),
(7882938402834407, 'DEFAULT', 'PROPERTY_DOWN', '/device/{deviceId}/property/down', NOW(), NOW()),
(7882938402834408, 'DEFAULT', 'COMMAND_UP', '/device/{deviceId}/command/up', NOW(), NOW()),
(7882938402834409, 'DEFAULT', 'COMMAND_DOWN', '/device/{deviceId}/command/down', NOW(), NOW()),
(7882938402834410, 'DEFAULT', 'SHADOW_UPDATE', '/device/{deviceId}/shadow/update', NOW(), NOW()),
(7882938402834411, 'DEFAULT', 'THING_MODEL_PUSH', '/device/{deviceId}/thing-model/push', NOW(), NOW());