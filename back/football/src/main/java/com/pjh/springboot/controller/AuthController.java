package com.pjh.springboot.controller;

import com.pjh.springboot.common.Result;
import com.pjh.springboot.config.JwtUtil;
import com.pjh.springboot.dto.UpdatePasswordDTO;
import com.pjh.springboot.dto.UpdateProfileDTO;
import com.pjh.springboot.dto.UserLoginDTO;
import com.pjh.springboot.dto.UserRegisterDTO;
import com.pjh.springboot.entity.SysUser;
import com.pjh.springboot.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Authentication controller.
 * @author football
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final JwtUtil jwtUtil;

    /**
     * User login.
     */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Valid @RequestBody UserLoginDTO loginDTO) {
        try {
            SysUser user = userService.login(loginDTO.getUsername(), loginDTO.getPassword());
            String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());
            user.setPassword(null);

            Map<String, Object> data = new HashMap<>();
            data.put("token", token);
            data.put("user", user);

            return Result.success(data, "Login success.");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * User registration.
     */
    @PostMapping("/register")
    public Result<String> register(@RequestBody SysUser user) {
        try {
            boolean success = userService.register(user);
            if (success) {
                return Result.success("Register success.");
            } else {
                return Result.error("Register failed.");
            }
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * Get current user info.
     */
    @GetMapping("/current-user")
    public Result<SysUser> getCurrentUser(@RequestHeader("Authorization") String token) {
        try {
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
            }

            Long userId = jwtUtil.getUserIdFromToken(token);
            SysUser user = userService.findById(userId);

            if (user != null) {
                user.setPassword(null);
                return Result.success(user);
            } else {
                return Result.error("User not found.");
            }
        } catch (Exception e) {
            return Result.error("Get user info failed.");
        }
    }

    @PutMapping("/profile")
    public Result<SysUser> updateProfile(
            @RequestHeader("Authorization") String token,
            @RequestBody UpdateProfileDTO dto) {
        try {
            Long userId = getUserIdFromHeader(token);
            if (userId == null) {
                return Result.error("Invalid token.");
            }

            SysUser user = userService.updateProfile(userId, dto);
            if (user != null) {
                user.setPassword(null);
            }

            return Result.success(user, "Profile updated.");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/password")
    public Result<String> updatePassword(
            @RequestHeader("Authorization") String token,
            @RequestBody UpdatePasswordDTO dto) {
        try {
            Long userId = getUserIdFromHeader(token);
            if (userId == null) {
                return Result.error("Invalid token.");
            }

            boolean updated = userService.updatePassword(userId, dto.getCurrentPassword(), dto.getNewPassword());
            if (updated) {
                return Result.success("Password updated.");
            }
            return Result.error("Password update failed.");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    private Long getUserIdFromHeader(String token) {
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        return jwtUtil.getUserIdFromToken(token);
    }
}
