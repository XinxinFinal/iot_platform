-- =============================================
-- 初始化数据
-- =============================================

-- 插入超级管理员角色
INSERT INTO sys_role (id, role_code, role_name, description, tenant_id) VALUES
('role_super_admin', 'SUPER_ADMIN', '超级管理员', '系统超级管理员，拥有所有权限', 1);

-- 插入超级管理员用户 (密码: mysql8)
-- 密码加密: MD5(mysql8{iot-platform})
INSERT INTO sys_user (id, username, password, nickname, status, tenant_id) VALUES
('user_super_admin', 'admin', 'b139f0640ae6dfc95bdb05ce931dae7f', '超级管理员', 'NORMAL', 1);

-- 关联超级管理员用户和角色
INSERT INTO sys_user_role (user_id, role_id) VALUES
('user_super_admin', 'role_super_admin');

-- 插入初始化菜单
INSERT INTO sys_menu (id, parent_id, menu_code, menu_name, menu_type, path, component, icon, sort_order, tenant_visible) VALUES
('menu_dashboard', NULL, 'dashboard', '仪表盘', 'MENU', '/dashboard', '/dashboard/index', 'DashboardOutlined', 1, 1),
('menu_system', NULL, 'system', '系统管理', 'DIRECTORY', NULL, NULL, 'SettingOutlined', 99, 0),
('menu_system_user', 'menu_system', 'system_user', '用户管理', 'MENU', '/system/user', '/system/UserList', 'UserOutlined', 1, 0),
('menu_system_role', 'menu_system', 'system_role', '角色管理', 'MENU', '/system/role', '/system/RoleList', 'TeamOutlined', 2, 0),
('menu_system_menu', 'menu_system', 'system_menu', '菜单管理', 'MENU', '/system/menu', '/system/MenuList', 'MenuOutlined', 3, 0),
('menu_tenant', NULL, 'tenant', '租户管理', 'DIRECTORY', NULL, NULL, 'ApartmentOutlined', 10, 0),
('menu_tenant_list', 'menu_tenant', 'tenant_list', '租户列表', 'MENU', '/tenant/list', '/tenant/TenantList', 'ClusterOutlined', 1, 0),
('menu_device', NULL, 'device', '设备管理', 'DIRECTORY', NULL, NULL, 'DeviceOutlined', 20, 1),
('menu_device_list', 'menu_device', 'device_list', '设备列表', 'MENU', '/device/list', '/device/DeviceList', 'OrderedListOutlined', 1, 1),
('menu_device_group', 'menu_device', 'device_group', '设备分组', 'MENU', '/device/group', '/device/DeviceGroup', 'FolderOutlined', 2, 1);

-- 插入系统管理菜单的权限
INSERT INTO sys_permission (id, permission_code, permission_name, permission_type, menu_id) VALUES
('perm_user_read', 'user:read', '查看用户', 'BUTTON', 'menu_system_user'),
('perm_user_create', 'user:create', '创建用户', 'BUTTON', 'menu_system_user'),
('perm_user_update', 'user:update', '更新用户', 'BUTTON', 'menu_system_user'),
('perm_user_delete', 'user:delete', '删除用户', 'BUTTON', 'menu_system_user'),
('perm_role_read', 'role:read', '查看角色', 'BUTTON', 'menu_system_role'),
('perm_role_create', 'role:create', '创建角色', 'BUTTON', 'menu_system_role'),
('perm_role_update', 'role:update', '更新角色', 'BUTTON', 'menu_system_role'),
('perm_role_delete', 'role:delete', '删除角色', 'BUTTON', 'menu_system_role'),
('perm_tenant_read', 'tenant:read', '查看租户', 'BUTTON', 'menu_tenant_list'),
('perm_tenant_create', 'tenant:create', '创建租户', 'BUTTON', 'menu_tenant_list'),
('perm_tenant_update', 'tenant:update', '更新租户', 'BUTTON', 'menu_tenant_list'),
('perm_tenant_delete', 'tenant:delete', '删除租户', 'BUTTON', 'menu_tenant_list');

-- 关联超级管理员角色和权限
INSERT INTO sys_role_permission (role_id, permission_id) VALUES
('role_super_admin', 'perm_user_read'),
('role_super_admin', 'perm_user_create'),
('role_super_admin', 'perm_user_update'),
('role_super_admin', 'perm_user_delete'),
('role_super_admin', 'perm_role_read'),
('role_super_admin', 'perm_role_create'),
('role_super_admin', 'perm_role_update'),
('role_super_admin', 'perm_role_delete'),
('role_super_admin', 'perm_tenant_read'),
('role_super_admin', 'perm_tenant_create'),
('role_super_admin', 'perm_tenant_update'),
('role_super_admin', 'perm_tenant_delete');
