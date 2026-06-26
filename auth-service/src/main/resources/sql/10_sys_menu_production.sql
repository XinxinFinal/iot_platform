-- 生产管理菜单
INSERT INTO sys_menu (id, parent_id, menu_code, menu_name, menu_type, path, component, icon, sort_order, visible, status, tenant_visible)
SELECT
    'MENU_PRODUCTION' as id,
    NULL as parent_id,
    'MENU_PRODUCTION' as menu_code,
    '生产管理' as menu_name,
    'MENU' as menu_type,
    '/production' as path,
    'production/index.vue' as component,
    'SetUp' as icon,
    25 as sort_order,
    1 as visible,
    'ACTIVE' as status,
    1 as tenant_visible
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_code = 'MENU_PRODUCTION');