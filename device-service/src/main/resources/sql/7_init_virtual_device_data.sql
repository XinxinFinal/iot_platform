-- ================================================================
-- IoT Platform 虚拟设备测试数据
-- 执行顺序：先执行表结构，再执行此初始化数据
-- ================================================================

-- 1. 创建产品品类（传感器）
INSERT INTO product_category (id, category_code, category_name, level, description, created_time, updated_time, deleted)
VALUES ('CAT_SENSOR', 'SENSOR', '传感器', 1, '各类传感器设备', NOW(), NOW(), 0)
ON DUPLICATE KEY UPDATE category_name = VALUES(category_name);

-- 2. 创建产品（温度传感器）
INSERT INTO product (id, product_code, product_name, tenant_id, category_id, description, status, created_time, updated_time, deleted)
VALUES ('PROD_TEMP_SENSOR', 'TEMP_SENSOR', '温度传感器', 1, 'CAT_SENSOR', '用于测量环境温度', 'ENABLED', NOW(), NOW(), 0)
ON DUPLICATE KEY UPDATE product_name = VALUES(product_name);

-- 3. 创建物模型（温度和湿度 DP 点）
INSERT INTO thing_model (id, product_id, identifier, name, data_type, unit, min, max, step, default_value, created_time, updated_time, deleted)
VALUES
('TM_TEMPERATURE', 'PROD_TEMP_SENSOR', 'temperature', '温度', 'float', '℃', -40, 85, 0.1, '25', NOW(), NOW(), 0),
('TM_HUMIDITY', 'PROD_TEMP_SENSOR', 'humidity', '湿度', 'float', '%', 0, 100, 0.1, '50', NOW(), NOW(), 0)
ON DUPLICATE KEY UPDATE name = VALUES(name);

-- 4. 创建虚拟设备
INSERT INTO device (id, device_name, device_code, product_id, tenant_id, status, device_type, protocol, is_virtual, virtual_config, created_time, updated_time, deleted)
VALUES (
    'DEV_VIRT_001',
    '虚拟温度传感器001',
    'VIRT_DEVICE_001',
    'PROD_TEMP_SENSOR',
    1,
    'INACTIVE',
    'DIRECT',
    'MQTT',
    1,
    '{"strategy": "SINE", "intervalMs": 5000, "host": "119.91.126.196", "port": 1883}',
    NOW(),
    NOW(),
    0
)
ON DUPLICATE KEY UPDATE device_name = VALUES(device_name);

-- 5. 创建第二个虚拟设备（HTTP 协议）
INSERT INTO device (id, device_name, device_code, product_id, tenant_id, status, device_type, protocol, is_virtual, virtual_config, created_time, updated_time, deleted)
VALUES (
    'DEV_VIRT_002',
    '虚拟温度传感器002',
    'VIRT_DEVICE_002',
    'PROD_TEMP_SENSOR',
    1,
    'INACTIVE',
    'DIRECT',
    'HTTP',
    1,
    '{"strategy": "RANDOM", "intervalMs": 3000, "host": "localhost", "port": 8081}',
    NOW(),
    NOW(),
    0
)
ON DUPLICATE KEY UPDATE device_name = VALUES(device_name);

-- ================================================================
-- 验证查询
-- ================================================================
SELECT '=== 产品品类 ===' AS info;
SELECT * FROM product_category WHERE deleted = 0;

SELECT '=== 产品 ===' AS info;
SELECT * FROM product WHERE deleted = 0;

SELECT '=== 物模型 ===' AS info;
SELECT * FROM thing_model WHERE deleted = 0;

SELECT '=== 虚拟设备 ===' AS info;
SELECT id, device_name, device_code, product_id, protocol, is_virtual, virtual_config, status
FROM device
WHERE is_virtual = 1 AND deleted = 0;
