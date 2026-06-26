-- 初始化菜单数据
-- 注意：需要先执行 6_sys_menu.sql 创建表结构

-- 清理可能存在的数据
DELETE FROM sys_menu WHERE deleted = 0;

-- 插入顶级目录
INSERT INTO sys_menu (id, parent_id, menu_code, menu_name, menu_type, path, icon, sort_order, status, visible, tenant_visible) VALUES
('DASHBOARD', NULL, 'DASHBOARD', '仪表盘', 'MENU', '/dashboard', 'Odometer', 0, 'ACTIVE', 1, 1),
('SYSTEM', NULL, 'SYSTEM', '系统管理', 'DIRECTORY', '/system', 'Setting', 100, 'ACTIVE', 1, 0),
('DEVICE', NULL, 'DEVICE', '设备管理', 'DIRECTORY', '/devices', 'Cpu', 10, 'ACTIVE', 1, 1),
('PRODUCT', NULL, 'PRODUCT', '产品管理', 'DIRECTORY', '/products', 'Goods', 20, 'ACTIVE', 1, 1),
('DATA', NULL, 'DATA', '数据查询', 'MENU', '/data', 'DataAnalysis', 40, 'ACTIVE', 1, 1),
('RULE', NULL, 'RULE', '规则引擎', 'DIRECTORY', '/rules', 'SetUp', 50, 'ACTIVE', 1, 1),
('NOTIFICATION', NULL, 'NOTIFICATION', '通知管理', 'MENU', '/notifications', 'Bell', 60, 'ACTIVE', 1, 1),
('VIRTUAL_DEVICE', NULL, 'VIRTUAL_DEVICE', '虚拟设备', 'MENU', '/virtual-devices', 'Monitor', 70, 'ACTIVE', 1, 1);

-- 插入设备管理的子菜单
INSERT INTO sys_menu (id, parent_id, menu_code, menu_name, menu_type, path, component, icon, sort_order, status, visible, tenant_visible) VALUES
('DEVICE_LIST', 'DEVICE', 'DEVICE_LIST', '设备列表', 'MENU', '/devices', 'device/index', 'List', 0, 'ACTIVE', 1, 1),
('DEVICE_GROUP', 'DEVICE', 'DEVICE_GROUP', '设备分组', 'MENU', '/device-groups', 'device/group', 'FolderOpened', 1, 'ACTIVE', 1, 1);

-- 插入产品管理的子菜单
INSERT INTO sys_menu (id, parent_id, menu_code, menu_name, menu_type, path, component, icon, sort_order, status, visible, tenant_visible) VALUES
('PRODUCT_LIST', 'PRODUCT', 'PRODUCT_LIST', '产品列表', 'MENU', '/products', 'product/index', 'Goods', 0, 'ACTIVE', 1, 1),
('PRODUCT_CATEGORY', 'PRODUCT', 'PRODUCT_CATEGORY', '产品品类', 'MENU', '/products/category', 'product/category', 'Folder', 1, 'ACTIVE', 1, 1);

-- 插入系统管理的子菜单
INSERT INTO sys_menu (id, parent_id, menu_code, menu_name, menu_type, path, component, icon, sort_order, status, visible, tenant_visible) VALUES
('MENU_MANAGE', 'SYSTEM', 'MENU_MANAGE', '菜单管理', 'MENU', '/system/menu', 'system/menu/index', 'Menu', 0, 'ACTIVE', 1, 0),
('USER_MANAGE', 'SYSTEM', 'USER_MANAGE', '用户管理', 'MENU', '/system/user', 'system/user/index', 'User', 1, 'ACTIVE', 1, 0),
('ROLE_MANAGE', 'SYSTEM', 'ROLE_MANAGE', '角色管理', 'MENU', '/system/role', 'system/role/index', 'Key', 2, 'ACTIVE', 1, 0),
('TENANT_MANAGE', 'SYSTEM', 'TENANT_MANAGE', '租户管理', 'MENU', '/system/tenant', 'system/tenant/index', 'OfficeBuilding', 3, 'ACTIVE', 1, 0);

-- 插入规则引擎的子菜单
INSERT INTO sys_menu (id, parent_id, menu_code, menu_name, menu_type, path, component, icon, sort_order, status, visible, tenant_visible) VALUES
('RULE_LIST', 'RULE', 'RULE_LIST', '规则列表', 'MENU', '/rules', 'rule/index', 'SetUp', 0, 'ACTIVE', 1, 1),
('SCENE_LIST', 'RULE', 'SCENE_LIST', '场景联动', 'MENU', '/scenes', 'scene/index', 'MagicStick', 1, 'ACTIVE', 1, 1);