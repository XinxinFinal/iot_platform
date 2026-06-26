-- 产品表添加字段（型号、通讯协议、配网方式、产品图片）
-- 执行时间：2026-05-20

-- 添加型号字段
ALTER TABLE `product` ADD COLUMN `model` VARCHAR(128) DEFAULT NULL COMMENT '型号' AFTER `category_id`;

-- 添加通讯协议字段
ALTER TABLE `product` ADD COLUMN `protocol` VARCHAR(32) DEFAULT NULL COMMENT '通讯协议：MQTT/COAP/HTTP/TCP/UDP/MODBUS/OPC_UA' AFTER `model`;

-- 添加配网方式字段
ALTER TABLE `product` ADD COLUMN `network_mode` VARCHAR(32) DEFAULT NULL COMMENT '配网方式：BLE/WIFI/BLE_WIFI/ETHERNET/ZIGBEE/QR_CODE/NFC' AFTER `protocol`;

-- 添加产品图片URL字段
ALTER TABLE `product` ADD COLUMN `image_url` VARCHAR(500) DEFAULT NULL COMMENT '产品图片URL' AFTER `network_mode`;
