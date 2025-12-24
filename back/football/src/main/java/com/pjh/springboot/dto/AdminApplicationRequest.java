package com.pjh.springboot.dto;

import lombok.Data;

import java.util.List;

@Data
public class AdminApplicationRequest {

    private String reason;

    private String description;

    private String experience;

    private String contactInfo;

    private List<String> expectedPermissions;
}
