-- ============================================================
-- 增量：新增「开发者文档」顶级菜单
-- 在线说明设备接入、MQTT 鉴权、REST API、排错和文档一致性
-- ============================================================
INSERT INTO sys_menu
    (id, parent_id, menu_code, menu_name, menu_type, path, component, icon, sort_order, status, visible, tenant_visible)
VALUES
    (7682938402834423, NULL, 'developer_docs', '开发者文档', 'MENU', '/developer-docs', '/developer-docs/index', 'Reading', 75, 'ACTIVE', 1, 1)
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
