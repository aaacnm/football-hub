package com.pjh.springboot.entity;

import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;

/**
 * 球队实体类
 * @author football
 */
@Data
public class Team {

    /** 球队ID */
    private Long id;

    /** 球队名称 */
    private String name;

    /** 球队logo */
    private String logo;

    /** 球队简介 */
    private String description;

    /** 队长ID */
    private Long captainId;

    /** 状态(0:解散,1:正常) */
    private Integer status;

    /** 最大球员数 */
    private Integer maxPlayers;

    /** 当前球员数 */
    private Integer currentPlayers;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    /** 队长数量 */
    private Integer captainCount;

    /** 副队长数量 */
    private Integer viceCaptainCount;

    /** 加入方式(1:邀请制, 2:申请制) */
    private Integer joinMethod;

    // 关联字段（不对应数据库列）
    /** 队长昵称 */
    private String captainNickname;

    /** 成员数量（实时统计） */
    private Integer memberCount;

    /** 审核状态(0:待审核, 1:审核通过, 2:审核拒绝) */
    private Integer reviewStatus;

    /** 审核时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime reviewTime;

    /** 审核管理员ID */
    private Long reviewerId;

    /** 审核备注/拒绝原因 */
    private String reviewMessage;

    /** 申请理由 */
    private String applyReason;

    // 审核管理员昵称（关联字段）
    private String reviewerNickname;

    // 加入方式常量
    public static final int JOIN_METHOD_INVITATION = 1; // 邀请制
    public static final int JOIN_METHOD_APPLICATION = 2; // 申请制

    // 审核状态常量
    public static final int REVIEW_STATUS_PENDING = 0;  // 待审核
    public static final int REVIEW_STATUS_APPROVED = 1; // 审核通过
    public static final int REVIEW_STATUS_REJECTED = 2; // 审核拒绝

    /**
     * 获取审核状态文本
     */
    public String getReviewStatusText() {
        if (reviewStatus == null) return "未知";
        switch (reviewStatus) {
            case REVIEW_STATUS_PENDING: return "待审核";
            case REVIEW_STATUS_APPROVED: return "审核通过";
            case REVIEW_STATUS_REJECTED: return "审核拒绝";
            default: return "未知";
        }
    }

    /**
     * 获取加入方式文本
     */
    public String getJoinMethodText() {
        if (joinMethod == null) return "未知";
        switch (joinMethod) {
            case JOIN_METHOD_INVITATION: return "邀请制";
            case JOIN_METHOD_APPLICATION: return "申请制";
            default: return "未知";
        }
    }
}