package com.pjh.springboot.service.impl;

import com.pjh.springboot.common.exception.BusinessException;
import com.pjh.springboot.config.JwtUtil;
import com.pjh.springboot.dto.UpdateProfileDTO;
import com.pjh.springboot.entity.SysUser;
import com.pjh.springboot.mapper.SysUserMapper;
import com.pjh.springboot.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 用户服务实现类
 * @author football
 */
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final SysUserMapper sysUserMapper;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean register(SysUser user) {
        if (user == null) {
            return false;
        }

        // 检查用户名是否已存在
        if (sysUserMapper.countByUsername(user.getUsername()) > 0) {
            throw new BusinessException("用户名已存在");
        }

        // 检查手机号是否已存在
        if (user.getMobile() != null && sysUserMapper.countByMobile(user.getMobile()) > 0) {
            throw new BusinessException("手机号已被注册");
        }

        // 加密密码
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // 设置默认值
        if (user.getRole() == null) {
            user.setRole(0); // 默认普通用户
        }
        if (user.getStatus() == null) {
            user.setStatus(1); // 默认正常状态
        }

        // 保存用户
        return sysUserMapper.insertUser(user) > 0;
    }

    @Override
    public SysUser login(String username, String password) {
        // 查询用户
        SysUser user = sysUserMapper.findByUsername(username);

        if (user == null) {
            throw new BusinessException("用户名或密码错误");
        }

        // 验证密码
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }

        // 检查用户状态
        if (user.getStatus() == 0) {
            throw new BusinessException("账号已被禁用，请联系管理员");
        }

        return user;
    }

    @Override
    public SysUser findByUsername(String username) {
        return sysUserMapper.findByUsername(username);
    }

    @Override
    public SysUser findById(Long id) {
        return sysUserMapper.findById(id);
    }

    @Override
    public boolean existsByUsername(String username) {
        return sysUserMapper.countByUsername(username) > 0;
    }

    @Override
    public boolean existsByMobile(String mobile) {
        if (mobile == null) {
            return false;
        }
        return sysUserMapper.countByMobile(mobile) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SysUser updateProfile(Long id, UpdateProfileDTO dto) {
        if (id == null || dto == null) {
            throw new BusinessException("Invalid user data.");
        }

        SysUser current = sysUserMapper.findById(id);
        if (current == null) {
            throw new BusinessException("User not found.");
        }

        String newMobile = dto.getMobile();
        if (newMobile != null && !newMobile.isBlank() && !newMobile.equals(current.getMobile())) {
            if (sysUserMapper.countByMobile(newMobile) > 0) {
                throw new BusinessException("Mobile already exists.");
            }
        }

        SysUser update = new SysUser();
        update.setId(id);
        update.setNickname(dto.getNickname());
        update.setMobile(dto.getMobile());
        update.setAvatar(dto.getAvatar());

        sysUserMapper.updateProfile(update);
        return sysUserMapper.findById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updatePassword(Long id, String currentPassword, String newPassword) {
        if (id == null || currentPassword == null || newPassword == null) {
            throw new BusinessException("Invalid password data.");
        }

        SysUser user = sysUserMapper.findById(id);
        if (user == null) {
            throw new BusinessException("User not found.");
        }

        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            throw new BusinessException("Current password is incorrect.");
        }

        String encoded = passwordEncoder.encode(newPassword);
        return sysUserMapper.updatePasswordById(id, encoded) > 0;
    }
}
