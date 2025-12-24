/*
 Navicat Premium Dump SQL

 Source Server         : pjh666
 Source Server Type    : MySQL
 Source Server Version : 80025 (8.0.25)
 Source Host           : 106.53.194.250:43306
 Source Schema         : 202301020324

 Target Server Type    : MySQL
 Target Server Version : 80025 (8.0.25)
 File Encoding         : 65001

 Date: 22/12/2025 21:13:53
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for f_match
-- ----------------------------
DROP TABLE IF EXISTS `f_match`;
CREATE TABLE `f_match`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '比赛ID',
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '比赛标题',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '比赛描述',
  `match_time` datetime NOT NULL COMMENT '比赛时间',
  `location` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '比赛地点',
  `max_teams` int NOT NULL DEFAULT 8 COMMENT '最大参赛队伍数',
  `current_teams` int NULL DEFAULT 0 COMMENT '当前报名队伍数',
  `match_type` tinyint NULL DEFAULT 1 COMMENT '比赛类型(1:友谊赛,2:联赛,3:杯赛)',
  `status` tinyint NULL DEFAULT 0 COMMENT '状态(0:报名中,1:报名截止,2:进行中,3:已结束,4:已取消)',
  `registration_start_time` datetime NULL DEFAULT NULL COMMENT '报名开始时间',
  `registration_end_time` datetime NULL DEFAULT NULL COMMENT '报名截止时间',
  `organizer_id` bigint NULL DEFAULT NULL COMMENT '组织者ID',
  `contact_info` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '联系方式',
  `prize_info` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '奖励信息',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_match_time`(`match_time` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_organizer_id`(`organizer_id` ASC) USING BTREE,
  CONSTRAINT `f_match_ibfk_1` FOREIGN KEY (`organizer_id`) REFERENCES `f_sys_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '比赛表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for f_match_result
-- ----------------------------
DROP TABLE IF EXISTS `f_match_result`;
CREATE TABLE `f_match_result`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '结果ID',
  `match_id` bigint NOT NULL COMMENT '比赛ID',
  `team1_id` bigint NOT NULL COMMENT '队伍1ID',
  `team2_id` bigint NOT NULL COMMENT '队伍2ID',
  `team1_score` int NULL DEFAULT 0 COMMENT '队伍1得分',
  `team2_score` int NULL DEFAULT 0 COMMENT '队伍2得分',
  `winner_id` bigint NULL DEFAULT NULL COMMENT '获胜队伍ID',
  `match_stage` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '比赛阶段(小组赛,半决赛,决赛等)',
  `is_penalty` tinyint NULL DEFAULT 0 COMMENT '是否点球大战(0:否,1:是)',
  `team1_penalty` int NULL DEFAULT NULL COMMENT '队伍1点球数',
  `team2_penalty` int NULL DEFAULT NULL COMMENT '队伍2点球数',
  `match_duration` int NULL DEFAULT NULL COMMENT '比赛时长(分钟)',
  `referee_id` bigint NULL DEFAULT NULL COMMENT '主裁判ID',
  `weather` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '天气情况',
  `spectators_num` int NULL DEFAULT NULL COMMENT '观众人数',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `winner_id`(`winner_id` ASC) USING BTREE,
  INDEX `referee_id`(`referee_id` ASC) USING BTREE,
  INDEX `idx_match_id`(`match_id` ASC) USING BTREE,
  INDEX `idx_team1_id`(`team1_id` ASC) USING BTREE,
  INDEX `idx_team2_id`(`team2_id` ASC) USING BTREE,
  CONSTRAINT `f_match_result_ibfk_1` FOREIGN KEY (`match_id`) REFERENCES `f_match` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `f_match_result_ibfk_2` FOREIGN KEY (`team1_id`) REFERENCES `f_team` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `f_match_result_ibfk_3` FOREIGN KEY (`team2_id`) REFERENCES `f_team` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `f_match_result_ibfk_4` FOREIGN KEY (`winner_id`) REFERENCES `f_team` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `f_match_result_ibfk_5` FOREIGN KEY (`referee_id`) REFERENCES `f_sys_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '比赛结果表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for f_match_schedule
-- ----------------------------
DROP TABLE IF EXISTS `f_match_schedule`;
CREATE TABLE `f_match_schedule`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '赛程ID',
  `match_id` bigint NOT NULL COMMENT '比赛ID',
  `round_num` int NOT NULL COMMENT '轮次',
  `team1_id` bigint NOT NULL COMMENT '主队ID',
  `team2_id` bigint NOT NULL COMMENT '客队ID',
  `match_time` datetime NOT NULL COMMENT '比赛时间',
  `venue` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '比赛场地',
  `status` tinyint NULL DEFAULT 0 COMMENT '状态(0:未开始,1:进行中,2:已结束)',
  `result_id` bigint NULL DEFAULT NULL COMMENT '结果ID',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `result_id`(`result_id` ASC) USING BTREE,
  INDEX `idx_match_id`(`match_id` ASC) USING BTREE,
  INDEX `idx_team1_id`(`team1_id` ASC) USING BTREE,
  INDEX `idx_team2_id`(`team2_id` ASC) USING BTREE,
  INDEX `idx_match_time`(`match_time` ASC) USING BTREE,
  CONSTRAINT `f_match_schedule_ibfk_1` FOREIGN KEY (`match_id`) REFERENCES `f_match` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `f_match_schedule_ibfk_2` FOREIGN KEY (`team1_id`) REFERENCES `f_team` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `f_match_schedule_ibfk_3` FOREIGN KEY (`team2_id`) REFERENCES `f_team` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `f_match_schedule_ibfk_4` FOREIGN KEY (`result_id`) REFERENCES `f_match_result` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '比赛赛程表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for f_registration
-- ----------------------------
DROP TABLE IF EXISTS `f_registration`;
CREATE TABLE `f_registration`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '报名ID',
  `match_id` bigint NOT NULL COMMENT '比赛ID',
  `team_id` bigint NOT NULL COMMENT '球队ID',
  `status` tinyint NULL DEFAULT 0 COMMENT '状态(0:待审核,1:已通过,2:已拒绝,3:已取消)',
  `apply_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '申请时间',
  `audit_time` datetime NULL DEFAULT NULL COMMENT '审核时间',
  `auditor_id` bigint NULL DEFAULT NULL COMMENT '审核人ID',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备注',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_match_team`(`match_id` ASC, `team_id` ASC) USING BTREE,
  INDEX `auditor_id`(`auditor_id` ASC) USING BTREE,
  INDEX `idx_match_id`(`match_id` ASC) USING BTREE,
  INDEX `idx_team_id`(`team_id` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  CONSTRAINT `f_registration_ibfk_1` FOREIGN KEY (`match_id`) REFERENCES `f_match` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `f_registration_ibfk_2` FOREIGN KEY (`team_id`) REFERENCES `f_team` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `f_registration_ibfk_3` FOREIGN KEY (`auditor_id`) REFERENCES `f_sys_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '报名表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for f_sys_user
-- ----------------------------
DROP TABLE IF EXISTS `f_sys_user`;
CREATE TABLE `f_sys_user`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '用户名',
  `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '密码(BCrypt加密)',
  `nickname` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '昵称',
  `mobile` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '手机号',
  `avatar` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '头像URL',
  `role` tinyint NULL DEFAULT 0 COMMENT '角色(0:普通用户,1:管理员)',
  `status` tinyint NULL DEFAULT 1 COMMENT '状态(0:禁用,1:正常)',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `username`(`username` ASC) USING BTREE,
  INDEX `idx_username`(`username` ASC) USING BTREE,
  INDEX `idx_mobile`(`mobile` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 9 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for f_team
-- ----------------------------
DROP TABLE IF EXISTS `f_team`;
CREATE TABLE `f_team`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '球队ID',
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '球队名称',
  `logo` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '球队logo',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '球队简介',
  `captain_id` bigint NOT NULL COMMENT '队长ID',
  `status` tinyint NULL DEFAULT 1 COMMENT '状态(0:解散,1:正常)',
  `max_players` int NULL DEFAULT 30 COMMENT '最大球员数',
  `current_players` int NULL DEFAULT 0 COMMENT '当前球员数',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `captain_count` int NULL DEFAULT 1 COMMENT '队长数量',
  `vice_captain_count` int NULL DEFAULT 0 COMMENT '副队长数量',
  `join_method` tinyint NULL DEFAULT 1 COMMENT '加入方式(1:邀请制, 2:申请制)',
  `review_status` tinyint NULL DEFAULT 0 COMMENT '审核状态: 0-待审核, 1-审核通过, 2-审核拒绝',
  `review_time` datetime NULL DEFAULT NULL COMMENT '审核时间',
  `reviewer_id` bigint NULL DEFAULT NULL COMMENT '审核管理员ID',
  `review_message` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '审核备注/拒绝原因',
  `apply_reason` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '申请理由',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_captain_id`(`captain_id` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  CONSTRAINT `f_team_ibfk_1` FOREIGN KEY (`captain_id`) REFERENCES `f_sys_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 24 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '球队表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for f_team_application
-- ----------------------------
DROP TABLE IF EXISTS `f_team_application`;
CREATE TABLE `f_team_application`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '申请ID',
  `team_id` bigint NOT NULL COMMENT '球队ID',
  `user_id` bigint NOT NULL COMMENT '申请人ID',
  `message` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '申请留言',
  `position` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '申请位置',
  `jersey_number` int NULL DEFAULT NULL COMMENT '球衣号码',
  `status` tinyint NULL DEFAULT 0 COMMENT '状态(0:待审核,1:已通过,2:已拒绝)',
  `apply_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '申请时间',
  `process_time` datetime NULL DEFAULT NULL COMMENT '处理时间',
  `processor_id` bigint NULL DEFAULT NULL COMMENT '处理人ID',
  `process_message` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '处理备注',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_team_user_application`(`team_id` ASC, `user_id` ASC) USING BTREE,
  INDEX `processor_id`(`processor_id` ASC) USING BTREE,
  INDEX `idx_team_id`(`team_id` ASC) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  CONSTRAINT `f_team_application_ibfk_1` FOREIGN KEY (`team_id`) REFERENCES `f_team` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `f_team_application_ibfk_2` FOREIGN KEY (`user_id`) REFERENCES `f_sys_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `f_team_application_ibfk_3` FOREIGN KEY (`processor_id`) REFERENCES `f_sys_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '球队申请表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for f_team_invitation
-- ----------------------------
DROP TABLE IF EXISTS `f_team_invitation`;
CREATE TABLE `f_team_invitation`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '邀请ID',
  `team_id` bigint NOT NULL COMMENT '球队ID',
  `captain_user_id` bigint NOT NULL COMMENT '队长用户ID',
  `invited_user_id` bigint NOT NULL COMMENT '被邀请用户ID',
  `invitation_code` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '邀请码',
  `message` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '邀请留言',
  `status` tinyint NULL DEFAULT 0 COMMENT '邀请状态(0:待接受, 1:已接受, 2:已拒绝, 3:已过期)',
  `sent_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发送时间',
  `respond_time` datetime NULL DEFAULT NULL COMMENT '响应时间',
  `expire_time` datetime NULL DEFAULT NULL COMMENT '过期时间',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_team_id`(`team_id` ASC) USING BTREE,
  INDEX `idx_captain_id`(`captain_user_id` ASC) USING BTREE,
  INDEX `idx_invited_id`(`invited_user_id` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_code`(`invitation_code` ASC) USING BTREE,
  CONSTRAINT `fk_ti_captain` FOREIGN KEY (`captain_user_id`) REFERENCES `f_sys_user` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `fk_ti_invited` FOREIGN KEY (`invited_user_id`) REFERENCES `f_sys_user` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `fk_ti_team` FOREIGN KEY (`team_id`) REFERENCES `f_team` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '球队邀请表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for f_team_membership
-- ----------------------------
DROP TABLE IF EXISTS `f_team_membership`;
CREATE TABLE `f_team_membership`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '申请ID',
  `team_id` bigint NOT NULL COMMENT '球队ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `captain_user_id` bigint NOT NULL COMMENT '邀请队长的用户ID',
  `position` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '场上位置',
  `jersey_number` int NULL DEFAULT NULL COMMENT '球衣号码',
  `status` tinyint NULL DEFAULT 0 COMMENT '申请状态(0:待审核, 1:已通过, 2:已拒绝, 3:已离开)',
  `role` tinyint NULL DEFAULT 1 COMMENT '角色(1:普通队员, 2:副队长, 3:队长)',
  `apply_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '申请时间',
  `process_time` datetime NULL DEFAULT NULL COMMENT '处理时间',
  `leave_time` datetime NULL DEFAULT NULL COMMENT '离开时间',
  `message` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '申请/离开留言',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_team_user_active`(`team_id` ASC, `user_id` ASC, `status` ASC) USING BTREE,
  INDEX `idx_team_id`(`team_id` ASC) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_role`(`role` ASC) USING BTREE,
  INDEX `fk_tm_captain`(`captain_user_id` ASC) USING BTREE,
  CONSTRAINT `fk_tm_captain` FOREIGN KEY (`captain_user_id`) REFERENCES `f_sys_user` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `fk_tm_team` FOREIGN KEY (`team_id`) REFERENCES `f_team` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `fk_tm_user` FOREIGN KEY (`user_id`) REFERENCES `f_sys_user` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 29 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '球队成员关系表' ROW_FORMAT = Dynamic;

SET FOREIGN_KEY_CHECKS = 1;
