-- ============================================================
-- 增量：系统管理下新增「模型配置」菜单
-- 适用于已初始化库（BIGINT 数值 ID），幂等
-- ============================================================
INSERT INTO sys_menu
    (id, parent_id, menu_code, menu_name, menu_type, path, component, icon, sort_order, tenant_visible)
VALUES
    (7682938402834421, 7682938402834363, 'system_ai_model', '模型配置', 'MENU', '/system/ai-models', 'system/ai-model/index', 'Setting', 4, 0)
ON DUPLICATE KEY UPDATE
    parent_id     = VALUES(parent_id),
    menu_name     = VALUES(menu_name),
    menu_type     = VALUES(menu_type),
    path          = VALUES(path),
    component     = VALUES(component),
    icon          = VALUES(icon),
    sort_order    = VALUES(sort_order),
    tenant_visible= VALUES(tenant_visible),
    deleted       = 0;
