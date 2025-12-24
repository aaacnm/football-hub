package com.pjh.springboot.controller;

import com.pjh.springboot.common.Result;
import com.pjh.springboot.config.JwtUtil;
import com.pjh.springboot.entity.Registration;
import com.pjh.springboot.service.RegistrationService;
import com.pjh.springboot.service.TeamMembershipService;
import com.pjh.springboot.vo.RegistrationDetailVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Registration controller.
 */
@RestController
@RequestMapping("/api/registrations")
@RequiredArgsConstructor
public class RegistrationController {

    private final RegistrationService registrationService;
    private final JwtUtil jwtUtil;
    private final TeamMembershipService teamMembershipService;

    /**
     * Create a registration.
     */
    @PostMapping
    public Result<String> createRegistration(@RequestBody Registration registration,
                                             @RequestHeader("Authorization") String token) {
        try {
            Long userId = getUserIdFromToken(token);
            if (userId == null) {
                return Result.error("Invalid token.");
            }
            if (registration.getMatchId() == null) {
                return Result.error("Match is required.");
            }
            if (registration.getTeamId() == null) {
                return Result.error("Team is required.");
            }
            boolean isMember = teamMembershipService.isMember(registration.getTeamId(), userId);
            boolean isCaptain = false;
            if (!isMember) {
                isCaptain = teamMembershipService.isCaptain(registration.getTeamId(), userId);
            }
            if (!isMember && !isCaptain) {
                return Result.error("You are not a member of this team.");
            }

            boolean success = registrationService.createRegistration(registration);
            if (success) {
                return Result.success("Registration submitted.");
            }
            return Result.error("Registration failed or already exists.");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * Get a registration by id.
     */
    @GetMapping("/{id}")
    public Result<Registration> getRegistration(@PathVariable Long id,
                                                @RequestHeader("Authorization") String token) {
        try {
            Long userId = getUserIdFromToken(token);
            if (userId == null) {
                return Result.error("Invalid token.");
            }

            Registration registration = registrationService.getRegistrationById(id);
            if (registration == null) {
                return Result.error("Registration not found.");
            }

            if (!isAdmin(token)) {
                boolean isMember = teamMembershipService.isMember(registration.getTeamId(), userId);
                boolean isCaptain = teamMembershipService.isCaptain(registration.getTeamId(), userId);
                if (!isMember && !isCaptain) {
                    return Result.error("Access denied.");
                }
            }

            return Result.success(registration, "Success.");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * Get registrations by match id (admin).
     */
    @GetMapping("/match/{matchId}")
    public Result<List<Registration>> getRegistrationsByMatch(@PathVariable Long matchId,
                                                              @RequestHeader("Authorization") String token) {
        try {
            if (!isAdmin(token)) {
                return Result.error("Access denied.");
            }

            List<Registration> registrations = registrationService.getRegistrationsByMatchId(matchId);
            return Result.success(registrations, "Success.");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * Get registrations by team id.
     */
    @GetMapping("/team/{teamId}")
    public Result<List<Registration>> getRegistrationsByTeam(@PathVariable Long teamId,
                                                             @RequestHeader("Authorization") String token) {
        try {
            Long userId = getUserIdFromToken(token);
            if (userId == null) {
                return Result.error("Invalid token.");
            }

            if (!isAdmin(token)) {
                boolean isMember = teamMembershipService.isMember(teamId, userId);
                boolean isCaptain = teamMembershipService.isCaptain(teamId, userId);
                if (!isMember && !isCaptain) {
                    return Result.error("Access denied.");
                }
            }

            List<Registration> registrations = registrationService.getRegistrationsByTeamId(teamId);
            return Result.success(registrations, "Success.");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * Admin registration list with details.
     */
    @GetMapping("/admin")
    public Result<List<RegistrationDetailVO>> getAdminRegistrations(@RequestParam(required = false) Integer status,
                                                                    @RequestParam(required = false) String matchTitle,
                                                                    @RequestParam(required = false) String teamName,
                                                                    @RequestParam(required = false) String startTime,
                                                                    @RequestParam(required = false) String endTime,
                                                                    @RequestHeader("Authorization") String token) {
        try {
            if (!isAdmin(token)) {
                return Result.error("Access denied.");
            }

            List<RegistrationDetailVO> registrations = registrationService.getAdminRegistrations(
                status, matchTitle, teamName, startTime, endTime
            );
            return Result.success(registrations, "Success.");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * Player registrations with details.
     */
    @GetMapping("/my")
    public Result<List<RegistrationDetailVO>> getMyRegistrations(@RequestParam(required = false) Integer status,
                                                                 @RequestParam(required = false) String matchTitle,
                                                                 @RequestParam(required = false) String startTime,
                                                                 @RequestParam(required = false) String endTime,
                                                                 @RequestHeader("Authorization") String token) {
        try {
            Long userId = getUserIdFromToken(token);
            if (userId == null) {
                return Result.error("Invalid token.");
            }

            List<RegistrationDetailVO> registrations = registrationService.getMyRegistrations(
                userId, status, matchTitle, startTime, endTime
            );
            return Result.success(registrations, "Success.");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * Review registration (admin).
     */
    @PutMapping("/{id}/audit")
    public Result<String> auditRegistration(@PathVariable Long id,
                                            @RequestBody Map<String, Object> auditData,
                                            @RequestHeader("Authorization") String token) {
        try {
            if (!isAdmin(token)) {
                return Result.error("Access denied.");
            }

            Integer status = (Integer) auditData.get("status");
            String remark = auditData.get("remark") != null ? auditData.get("remark").toString() : null;
            Long auditorId = getUserIdFromToken(token);

            boolean success = registrationService.updateRegistrationStatus(id, status, auditorId, remark);
            if (success) {
                String message = status == 1 ? "Approved." : "Rejected.";
                return Result.success(message);
            }
            return Result.error("Review failed.");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * Cancel a registration.
     */
    @DeleteMapping("/{id}")
    public Result<String> cancelRegistration(@PathVariable Long id,
                                             @RequestHeader("Authorization") String token) {
        try {
            Long userId = getUserIdFromToken(token);
            if (userId == null) {
                return Result.error("Invalid token.");
            }

            Registration registration = registrationService.getRegistrationById(id);
            if (registration == null) {
                return Result.error("Registration not found.");
            }

            if (!isAdmin(token)) {
                boolean isCaptain = teamMembershipService.isCaptain(registration.getTeamId(), userId);
                if (!isCaptain) {
                    return Result.error("Access denied.");
                }
            }

            boolean success = registrationService.cancelRegistration(id);
            if (success) {
                return Result.success("Registration canceled.");
            }
            return Result.error("Cancel failed.");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * Check if a team already registered for a match.
     */
    @GetMapping("/check")
    public Result<Boolean> checkRegistration(@RequestParam Long matchId,
                                             @RequestParam Long teamId) {
        try {
            boolean hasRegistered = registrationService.hasRegistered(matchId, teamId);
            return Result.success(hasRegistered, "Success.");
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


