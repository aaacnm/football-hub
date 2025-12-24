-- 创建比赛表 (与database_schema.sql保持一致)
CREATE TABLE IF NOT EXISTS f_match (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '比赛ID',
    title VARCHAR(200) NOT NULL COMMENT '比赛标题',
    description TEXT COMMENT '比赛描述',
    match_time DATETIME NOT NULL COMMENT '比赛时间',
    location VARCHAR(200) NOT NULL COMMENT '比赛地点',
    max_teams INT NOT NULL DEFAULT 8 COMMENT '最大参赛队伍数',
    current_teams INT DEFAULT 0 COMMENT '当前报名队伍数',
    match_type TINYINT DEFAULT 1 COMMENT '比赛类型(1:友谊赛,2:联赛,3:杯赛)',
    status TINYINT DEFAULT 0 COMMENT '状态(0:报名中,1:报名截止,2:进行中,3:已结束,4:已取消)',
    registration_start_time DATETIME COMMENT '报名开始时间',
    registration_end_time DATETIME COMMENT '报名截止时间',
    organizer_id BIGINT COMMENT '组织者ID',
    contact_info VARCHAR(100) COMMENT '联系方式',
    prize_info TEXT COMMENT '奖励信息',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_match_time (match_time),
    INDEX idx_status (status),
    INDEX idx_organizer_id (organizer_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='比赛表';