package com.pjh.springboot.dto;

import lombok.Data;
import jakarta.validation.constraints.NotNull;

/**
 * 球队审核DTO
 * @author PJH
 */
@Data
public class TeamReviewDTO {

    /** 审核状态(1:通过, 2:拒绝) */
    @NotNull(message = "审核状态不能为空")
    private Integer reviewStatus;

    /** 审核备注/拒绝原因 */
    private String reviewMessage;
}