-- ============================================================
-- 增量：补充「规则引擎」目录 + 「规则列表」「场景联动」子菜单
-- 适用于已用 8_init_data.sql（BIGINT 数值 ID）初始化的库
-- 幂等：按 menu_code 唯一键，存在则更新（含撤销软删除）
-- ============================================================
INSERT INTO sys_menu
    (id, parent_id, menu_code, menu_name, menu_type, path, component, icon, sort_order, status, visible, tenant_visible)
VALUES
    (7682938402834410, NULL,              'rule_engine', '规则引擎', 'DIRECTORY', NULL,      NULL,           'SetUp',      50, 'ACTIVE', 1, 1),
    (7682938402834411, 7682938402834410,  'rule_list',   '规则列表', 'MENU',      '/rules',  '/rule/index',  'SetUp',       1, 'ACTIVE', 1, 1),
    (7682938402834412, 7682938402834410,  'scene_list',  '场景联动', 'MENU',      '/scenes', '/scene/index', 'MagicStick',  2, 'ACTIVE', 1, 1)
ON DUPLICATE KEY UPDATE
    parent_id      = VALUES(parent_id),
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
