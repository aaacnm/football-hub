package com.pjh.springboot.service;

import com.pjh.springboot.entity.SysUser;

/**
 * 用户服务接口
 * @author football
 */
public interface UserService {

    /**
     * 用户注册
     * @param user 用户信息
     */
    boolean register(SysUser user);

    /**
     * 用户登录
     * @param username 用户�?     * @param password 密码
     * @return 用户信息
     */
    SysUser login(String username, String password);

    /**
     * 根据用户名查询用�?     * @param username 用户�?     * @return 用户信息
     */
    SysUser findByUsername(String username);

    /**
     * 根据ID查询用户
     * @param id 用户ID
     * @return 用户信息
     */
    SysUser findById(Long id);

    /**
     * 检查用户名是否存在
     * @param username 用户�?     * @return 是否存在
     */
    boolean existsByUsername(String username);

    /**
     * 检查手机号是否存在
     * @param mobile 手机�?     * @return 是否存在
     */
    boolean existsByMobile(String mobile);
    SysUser updateProfile(Long id, com.pjh.springboot.dto.UpdateProfileDTO dto);

    boolean updatePassword(Long id, String currentPassword, String newPassword);
}
