package com.pjh.springboot.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 球队邀请实体类
 *
 * @author PJH
 * @since 2024-12-20
 */
@Data
public class TeamInvitation {
    /**
     * 邀请ID
     */
    private Long id;

    /**
     * 球队ID
     */
    private Long teamId;

    /**
     * 队长用户ID
     */
    private Long captainUserId;

    /**
     * 被邀请用户ID
     */
    private Long invitedUserId;

    /**
     * 邀请码
     */
    private String invitationCode;

    /**
     * 邀请留言
     */
    private String message;

    /**
     * 邀请状态(0:待接受, 1:已接受, 2:已拒绝, 3:已过期)
     */
    private Integer status;

    /**
     * 发送时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime sentTime;

    /**
     * 响应时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime respondTime;

    /**
     * 过期时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime expireTime;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    // 关联字段（不对应数据库列）
    /**
     * 队长昵称
     */
    private String captainNickname;

    /**
     * 被邀请用户昵称
     */
    private String invitedNickname;

    /**
     * 球队名称
     */
    private String teamName;

    /**
     * 状态文本
     */
    private String statusText;

    // 状态常量
    public static final int STATUS_PENDING = 0;    // 待接受
    public static final int STATUS_ACCEPTED = 1;   // 已接受
    public static final int STATUS_REJECTED = 2;   // 已拒绝
    public static final int STATUS_EXPIRED = 3;    // 已过期

    /**
     * 获取状态文本
     */
    public String getStatusText() {
        if (status == null) return "未知";
        switch (status) {
            case STATUS_PENDING: return "待接受";
            case STATUS_ACCEPTED: return "已接受";
            case STATUS_REJECTED: return "已拒绝";
            case STATUS_EXPIRED: return "已过期";
            default: return "未知";
        }
    }

    /**
     * 检查邀请是否过期
     */
    public boolean isExpired() {
        if (expireTime == null) return false;
        return LocalDateTime.now().isAfter(expireTime);
    }
}