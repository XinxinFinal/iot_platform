-- ============================================================
-- 增量：新增「智能诊断」顶级菜单
-- AI 售后排查工作台，路径 /ai-diagnosis
-- ============================================================
INSERT INTO sys_menu
    (id, parent_id, menu_code, menu_name, menu_type, path, component, icon, sort_order, status, visible, tenant_visible)
VALUES
    (7682938402834422, NULL, 'ai_diagnosis', '智能诊断', 'MENU', '/ai-diagnosis', '/ai-diagnosis/index', 'Service', 65, 'ACTIVE', 1, 1)
ON DUPLICATE KEY UPDATE
    parent_id      = NULL,
    menu_name      = VALUES(menu_name),
    menu_type      = VALUES(menu_type),
    path           = VALUES(path),
    component      = VALUES(component),
    icon           = VALUES(icon),
    sort_order     = VALUES(sort_order),
    status         = VALUES(status),
    visible        = VALUES(visible),
    tenant_visible = VALUES(tenant_visible),
    deleted        = 0;
