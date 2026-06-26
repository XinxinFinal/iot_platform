-- ============================================================
-- 菜单收敛：下线旧「规则引擎」目录与「规则列表」，
-- 将「场景联动」提升为顶级菜单
-- 幂等：可重复执行；兼容已执行过 11_sys_menu_scene.sql 的库
-- ============================================================

-- 1. 移除旧规则引擎目录 + 规则列表
DELETE FROM sys_menu WHERE id IN (7682938402834410, 7682938402834411);
DELETE FROM sys_menu WHERE menu_code IN ('rule_engine', 'rule_list');

-- 2. 场景联动 升为顶级菜单（存在则更新为顶级，不存在则插入）
INSERT INTO sys_menu
    (id, parent_id, menu_code, menu_name, menu_type, path, component, icon, sort_order, status, visible, tenant_visible)
VALUES
    (7682938402834412, NULL, 'scene_list', '场景联动', 'MENU', '/scenes', '/scene/index', 'MagicStick', 50, 'ACTIVE', 1, 1)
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
