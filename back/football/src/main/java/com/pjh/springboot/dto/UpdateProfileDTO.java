package com.pjh.springboot.dto;

import lombok.Data;

@Data
public class UpdateProfileDTO {
    private String nickname;
    private String mobile;
    private String avatar;
}
