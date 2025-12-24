package com.pjh.springboot.dto;

import lombok.Data;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;

/**
 * 申请审核DTO
 * @author PJH
 * @since 2024-12-20
 */
@Data
public class ApplicationProcessDTO {

    /**
     * 审核状态：1-通过，2-拒绝
     */
    @NotNull(message = "状态不能为空")
    @Min(value = 1, message = "状态值必须是1（通过）或2（拒绝）")
    @Max(value = 2, message = "状态值必须是1（通过）或2（拒绝）")
    private Integer status;
}