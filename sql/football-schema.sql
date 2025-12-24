-- Football registration system schema (ASCII, MySQL 8)
-- This file aligns with current entities and mappers.

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

CREATE TABLE IF NOT EXISTS f_sys_user (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(50) NOT NULL,
  password VARCHAR(255) NOT NULL,
  nickname VARCHAR(50),
  mobile VARCHAR(20),
  avatar VARCHAR(255),
  role TINYINT DEFAULT 0,
  status TINYINT DEFAULT 1,
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_sys_user_username (username),
  KEY idx_sys_user_mobile (mobile),
  KEY idx_sys_user_role (role),
  KEY idx_sys_user_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS f_team (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(100) NOT NULL,
  logo VARCHAR(255),
  description TEXT,
  captain_id BIGINT NOT NULL,
  status TINYINT DEFAULT 1,
  max_players INT DEFAULT 30,
  current_players INT DEFAULT 0,
  captain_count INT DEFAULT 1,
  vice_captain_count INT DEFAULT 0,
  join_method TINYINT DEFAULT 1,
  review_status TINYINT DEFAULT 0,
  review_time DATETIME,
  reviewer_id BIGINT,
  review_message VARCHAR(500),
  apply_reason TEXT,
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_team_status (status),
  KEY idx_team_captain (captain_id),
  KEY idx_team_review (review_status),
  CONSTRAINT fk_team_captain FOREIGN KEY (captain_id) REFERENCES f_sys_user (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS f_team_membership (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  team_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  captain_user_id BIGINT NOT NULL,
  position VARCHAR(20),
  jersey_number INT,
  status TINYINT DEFAULT 0,
  role TINYINT DEFAULT 1,
  apply_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  process_time DATETIME,
  leave_time DATETIME,
  message TEXT,
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  KEY idx_tm_team (team_id),
  KEY idx_tm_user (user_id),
  KEY idx_tm_status (status),
  KEY idx_tm_role (role),
  CONSTRAINT fk_tm_team FOREIGN KEY (team_id) REFERENCES f_team (id),
  CONSTRAINT fk_tm_user FOREIGN KEY (user_id) REFERENCES f_sys_user (id),
  CONSTRAINT fk_tm_captain FOREIGN KEY (captain_user_id) REFERENCES f_sys_user (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS f_team_invitation (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  team_id BIGINT NOT NULL,
  captain_user_id BIGINT NOT NULL,
  invited_user_id BIGINT NOT NULL,
  invitation_code VARCHAR(20),
  message TEXT,
  status TINYINT DEFAULT 0,
  sent_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  respond_time DATETIME,
  expire_time DATETIME,
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  KEY idx_ti_team (team_id),
  KEY idx_ti_captain (captain_user_id),
  KEY idx_ti_invited (invited_user_id),
  KEY idx_ti_status (status),
  KEY idx_ti_code (invitation_code),
  CONSTRAINT fk_ti_team FOREIGN KEY (team_id) REFERENCES f_team (id),
  CONSTRAINT fk_ti_captain FOREIGN KEY (captain_user_id) REFERENCES f_sys_user (id),
  CONSTRAINT fk_ti_invited FOREIGN KEY (invited_user_id) REFERENCES f_sys_user (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS f_match (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  title VARCHAR(200) NOT NULL,
  description TEXT,
  match_time DATETIME NOT NULL,
  location VARCHAR(200) NOT NULL,
  max_teams INT DEFAULT 8,
  current_teams INT DEFAULT 0,
  match_type TINYINT DEFAULT 1,
  status TINYINT DEFAULT 0,
  registration_start_time DATETIME,
  registration_end_time DATETIME,
  organizer_id BIGINT,
  contact_info VARCHAR(100),
  prize_info TEXT,
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_match_time (match_time),
  KEY idx_match_status (status),
  KEY idx_match_organizer (organizer_id),
  CONSTRAINT fk_match_organizer FOREIGN KEY (organizer_id) REFERENCES f_sys_user (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS f_registration (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  match_id BIGINT NOT NULL,
  team_id BIGINT NOT NULL,
  status TINYINT DEFAULT 0,
  apply_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  audit_time DATETIME,
  auditor_id BIGINT,
  remark VARCHAR(500),
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_registration_match_team (match_id, team_id),
  KEY idx_registration_match (match_id),
  KEY idx_registration_team (team_id),
  KEY idx_registration_status (status),
  CONSTRAINT fk_registration_match FOREIGN KEY (match_id) REFERENCES f_match (id),
  CONSTRAINT fk_registration_team FOREIGN KEY (team_id) REFERENCES f_team (id),
  CONSTRAINT fk_registration_auditor FOREIGN KEY (auditor_id) REFERENCES f_sys_user (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS f_admin_application (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  reason VARCHAR(50) NOT NULL,
  description TEXT,
  experience TEXT,
  contact_info VARCHAR(100),
  expected_permissions VARCHAR(255),
  status TINYINT DEFAULT 0,
  auditor_id BIGINT,
  apply_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  audit_time DATETIME,
  remark VARCHAR(500),
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_admin_app_user (user_id),
  KEY idx_admin_app_status (status),
  KEY idx_admin_app_apply_time (apply_time),
  CONSTRAINT fk_admin_app_user FOREIGN KEY (user_id) REFERENCES f_sys_user (id),
  CONSTRAINT fk_admin_app_auditor FOREIGN KEY (auditor_id) REFERENCES f_sys_user (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

SET FOREIGN_KEY_CHECKS = 1;
