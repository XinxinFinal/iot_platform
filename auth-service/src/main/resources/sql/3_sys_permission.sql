-- 权限表
CREATE TABLE IF NOT EXISTS sys_permission (
    id                  VARCHAR(64)      NOT NULL COMMENT '权限ID',
    permission_code     VARCHAR(100)     NOT NULL COMMENT '权限代码',
    permission_name     VARCHAR(50)      NOT NULL COMMENT '权限名称',
    permission_type     VARCHAR(32)      NOT NULL COMMENT '权限类型: MENU=菜单权限, BUTTON=按钮权限, API=接口权限',
    menu_id             VARCHAR(64)       COMMENT '菜单ID',
    description         VARCHAR(255)      COMMENT '描述',
    status              VARCHAR(32)       DEFAULT 'NORMAL' COMMENT '状态',
    created_time        DATETIME         DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time        DATETIME         DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted             TINYINT          DEFAULT 0 COMMENT '删除标记',
    PRIMARY KEY (id),
    UNIQUE KEY uk_permission_code (permission_code),
    INDEX idx_menu_id (menu_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='权限表';
