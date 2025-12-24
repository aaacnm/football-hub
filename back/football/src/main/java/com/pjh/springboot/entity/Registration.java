package com.pjh.springboot.entity;

import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;

/**
 * 报名实体类
 * @author football
 */
@Data
public class Registration {

    /** 报名ID */
    private Long id;

    /** 比赛ID */
    private Long matchId;

    /** 球队ID */
    private Long teamId;

    /** 状态(0:待审核,1:已通过,2:已拒绝,3:已取消) */
    private Integer status;

    /** 申请时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime applyTime;

    /** 审核时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime auditTime;

    /** 审核人ID */
    private Long auditorId;

    /** 备注 */
    private String remark;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
}