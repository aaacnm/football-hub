package com.pjh.springboot.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AdminApplicationDetailVO {

    private Long id;

    private Long userId;

    private String username;

    private String nickname;

    private String reason;

    private String description;

    private String experience;

    private String contactInfo;

    private String expectedPermissions;

    private Integer status;

    private String auditorName;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime applyTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime auditTime;

    private String remark;
}
