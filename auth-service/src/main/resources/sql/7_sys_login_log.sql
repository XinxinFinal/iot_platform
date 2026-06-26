-- 登录日志表
CREATE TABLE IF NOT EXISTS sys_login_log (
    id              VARCHAR(64)      NOT NULL COMMENT '日志ID',
    user_id         VARCHAR(64)       COMMENT '用户ID',
    username        VARCHAR(64)       NOT NULL COMMENT '用户名',
    ip              VARCHAR(64)       COMMENT '登录IP',
    location        VARCHAR(255)      COMMENT '登录地点',
    device          VARCHAR(128)      COMMENT '设备信息',
    browser         VARCHAR(64)       COMMENT '浏览器',
    os              VARCHAR(64)       COMMENT '操作系统',
    status          VARCHAR(32)       COMMENT '登录状态: SUCCESS=成功, FAILED=失败',
    message         VARCHAR(255)      COMMENT '提示消息',
    login_time      DATETIME         DEFAULT CURRENT_TIMESTAMP COMMENT '登录时间',
    PRIMARY KEY (id),
    INDEX idx_user_id (user_id),
    INDEX idx_username (username),
    INDEX idx_login_time (login_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='登录日志表';
