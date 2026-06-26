-- =============================================
-- 初始化数据
-- 注意: ID使用雪花算法生成的数字 (BIGINT类型)
-- =============================================

-- 插入超级管理员角色
INSERT INTO sys_role (id, role_code, role_name, description, tenant_id) VALUES
(7482938402834340, 'SUPER_ADMIN', '超级管理员', '系统超级管理员，拥有所有权限', 1);

-- 插入超级管理员用户 (密码: admin123)
-- 密码加密: MD5(admin123{iot-platform})
INSERT INTO sys_user (id, username, password, nickname, status, tenant_id) VALUES
(7582938402834351, 'admin', '21898d8454b841922438123d602397f1', '超级管理员', 'NORMAL', 1);

-- 关联超级管理员用户和角色
INSERT INTO sys_user_role (user_id, role_id) VALUES
(7582938402834351, 7482938402834340);

-- 插入初始化菜单
INSERT INTO sys_menu (id, parent_id, menu_code, menu_name, menu_type, path, component, icon, sort_order, tenant_visible) VALUES
(7682938402834362, NULL, 'dashboard', '仪表盘', 'MENU', '/dashboard', '/dashboard/index', 'DashboardOutlined', 1, 1),
(7682938402834363, NULL, 'system', '系统管理', 'DIRECTORY', NULL, NULL, 'SettingOutlined', 99, 0),
(7682938402834364, 7682938402834363, 'system_user', '用户管理', 'MENU', '/system/user', '/system/UserList', 'UserOutlined', 1, 0),
(7682938402834365, 7682938402834363, 'system_role', '角色管理', 'MENU', '/system/role', '/system/RoleList', 'TeamOutlined', 2, 0),
(7682938402834366, 7682938402834363, 'system_menu', '菜单管理', 'MENU', '/system/menu', '/system/MenuList', 'MenuOutlined', 3, 0),
(7682938402834421, 7682938402834363, 'system_ai_model', '模型配置', 'MENU', '/system/ai-models', 'system/ai-model/index', 'Setting', 4, 0),
(7682938402834367, NULL, 'tenant', '租户管理', 'DIRECTORY', NULL, NULL, 'ApartmentOutlined', 10, 0),
(7682938402834368, 7682938402834367, 'tenant_list', '租户列表', 'MENU', '/tenant/list', '/tenant/TenantList', 'ClusterOutlined', 1, 0),
(7682938402834369, NULL, 'device', '设备管理', 'DIRECTORY', NULL, NULL, 'DeviceOutlined', 20, 1),
(7682938402834370, 7682938402834369, 'device_list', '设备列表', 'MENU', '/devices', '/device/index', 'OrderedListOutlined', 1, 1),
(7682938402834371, 7682938402834369, 'device_group', '设备分组', 'MENU', '/device-groups', '/device/group', 'FolderOutlined', 2, 1),
(7682938402834384, NULL, 'product', '产品管理', 'DIRECTORY', NULL, NULL, 'AppstoreOutlined', 25, 1),
(7682938402834385, 7682938402834384, 'product_list', '产品列表', 'MENU', '/products', '/product/index', 'FileTextOutlined', 1, 1),
(7682938402834386, 7682938402834384, 'product_category', '产品分类', 'MENU', '/products/category', '/product/category', 'FolderOutlined', 2, 1),
(7682938402834387, NULL, 'virtual_device', '虚拟设备', 'DIRECTORY', NULL, NULL, 'CloudOutlined', 30, 1),
(7682938402834388, 7682938402834387, 'virtual_device_list', '虚拟设备列表', 'MENU', '/virtual-devices', '/virtual-device/index', 'DesktopOutlined', 1, 1),
(7682938402834389, 7682938402834387, 'virtual_device_add', '添加虚拟设备', 'BUTTON', '/virtual-devices/add', '/virtual-device/add', 'PlusOutlined', 2, 1),
(7682938402834392, NULL, 'production', '生产管理', 'DIRECTORY', NULL, NULL, 'SetUpOutlined', 35, 1),
(7682938402834393, 7682938402834392, 'production_devices', '生产设备', 'MENU', '/production/devices', '/production/index', 'ToolOutlined', 1, 1);

-- 数据采集菜单（顺序在生产管理之后）
INSERT INTO sys_menu (id, parent_id, menu_code, menu_name, menu_type, path, component, icon, sort_order, status) VALUES
(7682938402834400, NULL, 'data_collection', '数据采集', 'DIRECTORY', NULL, NULL, 'DatabaseOutlined', 40, 1),
(7682938402834401, 7682938402834400, 'data_points', '设备数据点', 'MENU', '/data/points', '/data/points', 'LineChartOutlined', 1, 1),
(7682938402834402, 7682938402834400, 'data_events', '设备事件', 'MENU', '/data/events', '/data/events', 'AlertOutlined', 2, 1);

-- 场景联动菜单（顶级）
INSERT INTO sys_menu (id, parent_id, menu_code, menu_name, menu_type, path, component, icon, sort_order, tenant_visible) VALUES
(7682938402834412, NULL, 'scene_list', '场景联动', 'MENU', '/scenes', '/scene/index', 'MagicStick', 50, 1);

-- 数据采集菜单的权限
INSERT INTO sys_permission (id, permission_code, permission_name, permission_type, menu_id) VALUES
(7782938402834400, 'data:points:read', '查看设备数据点', 'BUTTON', 7682938402834401),
(7782938402834401, 'data:events:read', '查看设备事件', 'BUTTON', 7682938402834402);


-- 插入系统管理菜单的权限
INSERT INTO sys_permission (id, permission_code, permission_name, permission_type, menu_id) VALUES
(7782938402834372, 'user:read', '查看用户', 'BUTTON', 7682938402834364),
(7782938402834373, 'user:create', '创建用户', 'BUTTON', 7682938402834364),
(7782938402834374, 'user:update', '更新用户', 'BUTTON', 7682938402834364),
(7782938402834375, 'user:delete', '删除用户', 'BUTTON', 7682938402834364),
(7782938402834376, 'role:read', '查看角色', 'BUTTON', 7682938402834365),
(7782938402834377, 'role:create', '创建角色', 'BUTTON', 7682938402834365),
(7782938402834378, 'role:update', '更新角色', 'BUTTON', 7682938402834365),
(7782938402834379, 'role:delete', '删除角色', 'BUTTON', 7682938402834365),
(7782938402834380, 'tenant:read', '查看租户', 'BUTTON', 7682938402834368),
(7782938402834381, 'tenant:create', '创建租户', 'BUTTON', 7682938402834368),
(7782938402834382, 'tenant:update', '更新租户', 'BUTTON', 7682938402834368),
(7782938402834383, 'tenant:delete', '删除租户', 'BUTTON', 7682938402834368),
(7782938402834390, 'product:read', '查看产品', 'BUTTON', 7682938402834385),
(7782938402834391, 'product:create', '创建产品', 'BUTTON', 7682938402834385),
(7782938402834392, 'product:update', '更新产品', 'BUTTON', 7682938402834385),
(7782938402834393, 'product:delete', '删除产品', 'BUTTON', 7682938402834385),
(7782938402834394, 'product:read', '查看产品分类', 'BUTTON', 7682938402834386),
(7782938402834395, 'product:create', '创建产品分类', 'BUTTON', 7682938402834386),
(7782938402834396, 'product:update', '更新产品分类', 'BUTTON', 7682938402834386),
(7782938402834397, 'product:delete', '删除产品分类', 'BUTTON', 7682938402834386),
(7782938402834398, 'virtual:read', '查看虚拟设备', 'BUTTON', 7682938402834388),
(7782938402834399, 'virtual:create', '创建虚拟设备', 'BUTTON', 7682938402834388),
(7782938402834400, 'virtual:update', '更新虚拟设备', 'BUTTON', 7682938402834388),
(7782938402834401, 'virtual:delete', '删除虚拟设备', 'BUTTON', 7682938402834388),
(7782938402834402, 'production:read', '查看生产设备', 'BUTTON', 7682938402834393),
(7782938402834403, 'production:create', '创建生产设备', 'BUTTON', 7682938402834393),
(7782938402834404, 'production:update', '更新生产设备', 'BUTTON', 7682938402834393),
(7782938402834405, 'production:delete', '删除生产设备', 'BUTTON', 7682938402834393);

-- 关联超级管理员角色和权限
INSERT INTO sys_role_permission (role_id, permission_id) VALUES
(7482938402834340, 7782938402834372),
(7482938402834340, 7782938402834373),
(7482938402834340, 7782938402834374),
(7482938402834340, 7782938402834375),
(7482938402834340, 7782938402834376),
(7482938402834340, 7782938402834377),
(7482938402834340, 7782938402834378),
(7482938402834340, 7782938402834379),
(7482938402834340, 7782938402834380),
(7482938402834340, 7782938402834381),
(7482938402834340, 7782938402834382),
(7482938402834340, 7782938402834383),
(7482938402834340, 7782938402834390),
(7482938402834340, 7782938402834391),
(7482938402834340, 7782938402834392),
(7482938402834340, 7782938402834393),
(7482938402834340, 7782938402834394),
(7482938402834340, 7782938402834395),
(7482938402834340, 7782938402834396),
(7482938402834340, 7782938402834397),
(7482938402834340, 7782938402834398),
(7482938402834340, 7782938402834399),
(7482938402834340, 7782938402834400),
(7482938402834340, 7782938402834401),
(7482938402834340, 7782938402834402),
(7482938402834340, 7782938402834403),
(7482938402834340, 7782938402834404),
(7482938402834340, 7782938402834405);