-- 足球比赛报名系统数据库表创建脚本
-- 请在MySQL中执行此脚本

-- 1. 创建比赛表
CREATE TABLE IF NOT EXISTS f_match (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '比赛ID',
  name VARCHAR(200) NOT NULL COMMENT '比赛名称',
  description TEXT COMMENT '比赛描述',
  location VARCHAR(200) COMMENT '比赛地点',
  match_time TIMESTAMP NULL COMMENT '比赛时间',
  registration_deadline TIMESTAMP NULL COMMENT '报名截止时间',
  status INT DEFAULT 0 COMMENT '比赛状态(0:报名中,1:报名截止,2:进行中,3:已结束,4:已取消)',
  max_teams INT DEFAULT 10 COMMENT '最大报名队伍数',
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='比赛表';

-- 2. 添加索引
CREATE INDEX idx_match_name ON f_match(name);
CREATE INDEX idx_match_status ON f_match(status);
CREATE INDEX idx_match_create_time ON f_match(create_time);

-- 3. 显示表结构
DESCRIBE f_match;

-- 4. 显示创建结果
SELECT 'f_match table created successfully' as result;