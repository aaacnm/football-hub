package com.pjh.springboot.entity;

import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;

/**
 * 比赛实体类
 * @author football
 */
@Data
public class Match {

    /** 比赛ID */
    private Long id;

    /** 比赛标题 */
    private String title;

    /** 比赛描述 */
    private String description;

    /** 比赛时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime matchTime;

    /** 比赛地点 */
    private String location;

    /** 最大参赛队伍数 */
    private Integer maxTeams;

    /** 当前报名队伍数 */
    private Integer currentTeams;

    /** 比赛类型(1:友谊赛,2:联赛,3:杯赛) */
    private Integer matchType;

    /** 状态(0:报名中,1:报名截止,2:进行中,3:已结束,4:已取消) */
    private Integer status;

    /** 报名开始时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime registrationStartTime;

    /** 报名截止时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime registrationEndTime;

    /** 组织者ID */
    private Long organizerId;

    /** 联系方式 */
    private String contactInfo;

    /** 奖励信息 */
    private String prizeInfo;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
}