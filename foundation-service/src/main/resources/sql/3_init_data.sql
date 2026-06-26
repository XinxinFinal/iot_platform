-- 初始化租户数据
INSERT INTO `sys_tenant` (`id`, `tenant_code`, `tenant_name`, `contact_name`, `contact_phone`, `contact_email`, `status`, `expire_time`, `package_level`, `max_users`, `description`)
VALUES (1, 'DEFAULT', '默认租户', '管理员', '13800138000', 'admin@example.com', 1, '2030-12-31 23:59:59', 'ENTERPRISE', 100, '系统默认租户');