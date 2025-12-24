package com.pjh.springboot.vo;

import lombok.Data;

/**
 * 用户登录返回VO
 * @author football
 */
@Data
public class UserLoginVO {

    /** JWT Token */
    private String token;

    /** 用户信息 */
    private UserInfoVO userInfo;

    @Data
    public static class UserInfoVO {
        /** 用户ID */
        private Long id;

        /** 用户名 */
        private String username;

        /** 昵称 */
        private String nickname;

        /** 手机号 */
        private String mobile;

        /** 头像 */
        private String avatar;

        /** 角色 */
        private Integer role;
    }
}