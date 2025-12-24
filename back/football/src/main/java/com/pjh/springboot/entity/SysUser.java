package com.pjh.springboot.entity;

import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;

/**
 * 用户实体类
 * @author football
 */
@Data
public class SysUser {

    /** 用户ID */
    private Long id;

    /** 用户名 */
    private String username;

    /** 密码(BCrypt加密) */
    private String password;

    /** 昵称 */
    private String nickname;

    /** 手机号 */
    private String mobile;

    /** 头像URL */
    private String avatar;

    /** 角色(0:普通用户,1:管理员) */
    private Integer role;

    /** 状态(0:禁用,1:正常) */
    private Integer status;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
}