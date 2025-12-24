package com.pjh.springboot.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Registration detail view object with match and team info.
 */
@Data
public class RegistrationDetailVO {

    private Long id;

    private Long matchId;
    private String matchTitle;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime matchTime;
    private String matchLocation;
    private Integer matchStatus;
    private Integer matchMaxTeams;
    private Integer matchCurrentTeams;

    private Long teamId;
    private String teamName;
    private String teamLogo;
    private String teamDescription;
    private Long teamCaptainId;
    private String teamCaptainName;
    private String teamCaptainMobile;
    private Integer teamMemberCount;

    private Integer status;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime applyTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime auditTime;
    private Long auditorId;
    private String auditorName;
    private String remark;
}
