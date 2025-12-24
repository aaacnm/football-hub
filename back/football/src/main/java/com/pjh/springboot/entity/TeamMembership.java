package com.pjh.springboot.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 球队成员关系实体类
 *
 * @author PJH
 * @since 2024-12-20
 */
@Data
public class TeamMembership {
    /**
     * 申请ID
     */
    private Long id;

    /**
     * 球队ID
     */
    private Long teamId;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 邀请队长的用户ID
     */
    private Long captainUserId;

    /**
     * 场上位置
     */
    private String position;

    /**
     * 球衣号码
     */
    private Integer jerseyNumber;

    /**
     * 申请状态(0:待审核, 1:已通过, 2:已拒绝, 3:已离开)
     */
    private Integer status;

    /**
     * 角色(1:普通队员, 2:副队长, 3:队长)
     */
    private Integer role;

    /**
     * 申请时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime applyTime;

    /**
     * 处理时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime processTime;

    /**
     * 离开时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime leaveTime;

    /**
     * 申请/离开留言
     */
    private String message;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    // 关联字段（不对应数据库列）
    /**
     * 用户昵称
     */
    private String userNickname;

    /**
     * 用户名
     */
    private String username;

    /**
     * 队长昵称
     */
    private String captainNickname;

    /**
     * 球队名称
     */
    private String teamName;

    /**
     * 状态文本
     */
    private String statusText;

    /**
     * 角色文本
     */
    private String roleText;

    // 状态常量
    public static final int STATUS_PENDING = 0;    // 待审核
    public static final int STATUS_APPROVED = 1;   // 已通过
    public static final int STATUS_REJECTED = 2;   // 已拒绝
    public static final int STATUS_LEFT = 3;       // 已离开

    // 角色常量
    public static final int ROLE_MEMBER = 1;       // 普通队员
    public static final int ROLE_VICE_CAPTAIN = 2; // 副队长
    public static final int ROLE_CAPTAIN = 3;      // 队长

    /**
     * 获取状态文本
     */
    public String getStatusText() {
        if (status == null) return "未知";
        switch (status) {
            case STATUS_PENDING: return "待审核";
            case STATUS_APPROVED: return "已通过";
            case STATUS_REJECTED: return "已拒绝";
            case STATUS_LEFT: return "已离开";
            default: return "未知";
        }
    }

    /**
     * 获取角色文本
     */
    public String getRoleText() {
        if (role == null) return "未知";
        switch (role) {
            case ROLE_MEMBER: return "普通队员";
            case ROLE_VICE_CAPTAIN: return "副队长";
            case ROLE_CAPTAIN: return "队长";
            default: return "未知";
        }
    }
}