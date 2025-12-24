package com.pjh.springboot.controller;

import com.pjh.springboot.common.Result;
import com.pjh.springboot.config.JwtUtil;
import com.pjh.springboot.dto.AdminApplicationRequest;
import com.pjh.springboot.service.AdminApplicationService;
import com.pjh.springboot.vo.AdminApplicationDetailVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin-applications")
@RequiredArgsConstructor
public class AdminApplicationController {

    private final AdminApplicationService adminApplicationService;
    private final JwtUtil jwtUtil;

    @PostMapping
    public Result<String> submitApplication(@RequestBody AdminApplicationRequest request,
                                            @RequestHeader("Authorization") String token) {
        try {
            Long userId = getUserIdFromToken(token);
            if (userId == null) {
                return Result.error("Invalid token.");
            }

            adminApplicationService.submitApplication(userId, request);
            return Result.success("Application submitted.");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/my")
    public Result<AdminApplicationDetailVO> getMyApplication(@RequestHeader("Authorization") String token) {
        try {
            Long userId = getUserIdFromToken(token);
            if (userId == null) {
                return Result.error("Invalid token.");
            }

            AdminApplicationDetailVO application = adminApplicationService.getMyLatestApplication(userId);
            return Result.success(application, "Success.");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping
    public Result<List<AdminApplicationDetailVO>> getAdminApplications(@RequestParam(required = false) Integer status,
                                                                       @RequestParam(required = false) String username,
                                                                       @RequestParam(required = false) String startTime,
                                                                       @RequestParam(required = false) String endTime,
                                                                       @RequestHeader("Authorization") String token) {
        try {
            if (!isAdmin(token)) {
                return Result.error("Access denied.");
            }

            List<AdminApplicationDetailVO> applications = adminApplicationService.getAdminApplications(
                status, username, startTime, endTime
            );
            return Result.success(applications, "Success.");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{id}/audit")
    public Result<String> auditApplication(@PathVariable Long id,
                                           @RequestBody Map<String, Object> payload,
                                           @RequestHeader("Authorization") String token) {
        try {
            if (!isAdmin(token)) {
                return Result.error("Access denied.");
            }

            Integer status = (Integer) payload.get("status");
            String remark = payload.get("remark") != null ? payload.get("remark").toString() : null;
            Long auditorId = getUserIdFromToken(token);

            boolean success = adminApplicationService.auditApplication(id, status, auditorId, remark);
            if (success) {
                return Result.success(status != null && status == 1 ? "Approved." : "Rejected.");
            }
            return Result.error("Review failed.");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    private Long getUserIdFromToken(String token) {
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        return jwtUtil.getUserIdFromToken(token);
    }

    private boolean isAdmin(String token) {
        try {
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            Integer role = jwtUtil.getRoleFromToken(token);
            return role != null && role == 1;
        } catch (Exception e) {
            return false;
        }
    }
}
