package com.pjh.springboot.controller;

import com.pjh.springboot.common.Result;
import com.pjh.springboot.config.JwtUtil;
import com.pjh.springboot.entity.SysUser;
import com.pjh.springboot.service.TeamWorkflowService;
import com.pjh.springboot.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/teams")
@RequiredArgsConstructor
public class TeamController {

    private final JwtUtil jwtUtil;
    private final TeamWorkflowService teamWorkflowService;
    private final UserService userService;

    private Long getCurrentUserId(HttpServletRequest request) {
        String token = getTokenFromRequest(request);
        if (token != null && jwtUtil.validateToken(token)) {
            return jwtUtil.getUserIdFromToken(token);
        }
        return null;
    }

    private String getTokenFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }

    @GetMapping
    public Result<List<Map<String, Object>>> getTeams(HttpServletRequest request) {
        try {
            return Result.success(teamWorkflowService.listApprovedTeams());
        } catch (Exception e) {
            log.error("Failed to load team list", e);
            return Result.error("Failed to load team list: " + e.getMessage());
        }
    }

    @GetMapping("/my")
    public Result<List<Map<String, Object>>> getMyTeams(HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            if (userId == null) {
                return Result.error("User not logged in");
            }
            return Result.success(teamWorkflowService.listUserTeams(userId));
        } catch (Exception e) {
            log.error("Failed to load user teams", e);
            return Result.error("Failed to load user teams: " + e.getMessage());
        }
    }

    @PostMapping
    public Result<String> createTeam(@RequestBody Map<String, Object> teamData, HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            if (userId == null) {
                return Result.error("User not logged in");
            }

            String name = (String) teamData.get("name");
            String description = (String) teamData.get("description");
            String logo = (String) teamData.get("logo");

            if (name == null || name.trim().isEmpty()) {
                return Result.error("Team name is required");
            }
            if (name.length() < 2 || name.length() > 50) {
                return Result.error("Team name length must be 2-50 characters");
            }

            teamWorkflowService.createTeam(userId, name, description, logo);
            return Result.success("Team application submitted");
        } catch (Exception e) {
            log.error("Failed to create team", e);
            return Result.error("Failed to create team: " + e.getMessage());
        }
    }

    @GetMapping("/pending")
    public Result<List<Map<String, Object>>> getPendingTeamApplications(HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            if (userId == null) {
                return Result.error("User not logged in");
            }
            return Result.success(teamWorkflowService.listPendingTeamApplications(userId));
        } catch (Exception e) {
            log.error("Failed to load pending team applications", e);
            return Result.error("Failed to load pending team applications: " + e.getMessage());
        }
    }

    @PostMapping("/{teamId}/review")
    public Result<String> reviewTeamApplication(
            @PathVariable Long teamId,
            @RequestBody Map<String, Object> reviewData,
            HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            if (userId == null) {
                return Result.error("User not logged in");
            }

            Integer reviewStatus = (Integer) reviewData.get("reviewStatus");
            String reviewMessage = (String) reviewData.get("reviewMessage");
            if (reviewStatus == null || (reviewStatus != 1 && reviewStatus != 2)) {
                return Result.error("Invalid review status");
            }

            teamWorkflowService.reviewTeamApplication(teamId, reviewStatus, reviewMessage, userId);
            return Result.success("Review completed");
        } catch (Exception e) {
            log.error("Failed to review team application", e);
            return Result.error("Failed to review team application: " + e.getMessage());
        }
    }

    @PostMapping("/{teamId}/apply")
    public Result<String> applyJoinTeam(@PathVariable Long teamId,
                                        @RequestBody Map<String, Object> applyData,
                                        HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            if (userId == null) {
                return Result.error("User not logged in");
            }

            teamWorkflowService.applyJoinTeam(teamId, userId, applyData);
            return Result.success("Application submitted");
        } catch (Exception e) {
            log.error("Failed to apply for team", e);
            return Result.error("Failed to apply for team: " + e.getMessage());
        }
    }

    @GetMapping("/{teamId}")
    public Result<Map<String, Object>> getTeamById(@PathVariable Long teamId) {
        try {
            return Result.success(teamWorkflowService.getTeamDetail(teamId));
        } catch (Exception e) {
            log.error("Failed to load team detail", e);
            return Result.error("Failed to load team detail: " + e.getMessage());
        }
    }

    @PostMapping("/{teamId}/dissolve")
    public Result<String> dissolveTeam(@PathVariable Long teamId, HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            if (userId == null) {
                return Result.error("User not logged in");
            }

            teamWorkflowService.dissolveTeam(teamId, userId);
            return Result.success("Team dissolved");
        } catch (Exception e) {
            log.error("Failed to dissolve team", e);
            return Result.error("Failed to dissolve team: " + e.getMessage());
        }
    }

    @PostMapping("/{teamId}/leave")
    public Result<String> leaveTeam(@PathVariable Long teamId,
                                    @RequestBody(required = false) Map<String, Object> data,
                                    HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            if (userId == null) {
                return Result.error("User not logged in");
            }

            String reason = data != null ? (String) data.get("message") : null;
            teamWorkflowService.leaveTeam(teamId, userId, reason);
            return Result.success("Left team successfully");
        } catch (Exception e) {
            log.error("Failed to leave team", e);
            return Result.error("Failed to leave team: " + e.getMessage());
        }
    }

    @GetMapping("/{teamId}/members")
    public Result<List<Map<String, Object>>> getTeamMembers(@PathVariable Long teamId, HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            if (userId == null) {
                return Result.error("User not logged in");
            }

            return Result.success(teamWorkflowService.getTeamMembers(teamId, userId));
        } catch (Exception e) {
            log.error("Failed to load team members", e);
            return Result.error("Failed to load team members: " + e.getMessage());
        }
    }

    @GetMapping("/{teamId}/applications/pending")
    public Result<List<Map<String, Object>>> getPendingApplications(@PathVariable Long teamId, HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            if (userId == null) {
                return Result.error("User not logged in");
            }

            return Result.success(teamWorkflowService.getPendingApplications(teamId, userId));
        } catch (Exception e) {
            log.error("Failed to load pending applications", e);
            return Result.error("Failed to load pending applications: " + e.getMessage());
        }
    }

    @PostMapping("/{teamId}/applications/{applicationId}/process")
    public Result<String> processApplication(
            @PathVariable Long teamId,
            @PathVariable Long applicationId,
            @RequestBody Map<String, Object> processData,
            HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            if (userId == null) {
                return Result.error("User not logged in");
            }

            Integer status = (Integer) processData.get("status");
            if (status == null || (status != 1 && status != 2)) {
                return Result.error("Invalid status");
            }

            teamWorkflowService.processApplication(teamId, applicationId, status, userId);
            return Result.success("Application processed");
        } catch (Exception e) {
            log.error("Failed to process application", e);
            return Result.error("Failed to process application: " + e.getMessage());
        }
    }

    @PostMapping("/{teamId}/remove/{memberId}")
    public Result<String> removeMember(
            @PathVariable Long teamId,
            @PathVariable Long memberId,
            @RequestBody(required = false) Map<String, String> data,
            HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            if (userId == null) {
                return Result.error("User not logged in");
            }

            String reason = data != null ? data.get("reason") : null;
            teamWorkflowService.removeMember(teamId, memberId, userId, reason);
            return Result.success("Member removed");
        } catch (Exception e) {
            log.error("Failed to remove member", e);
            return Result.error("Failed to remove member: " + e.getMessage());
        }
    }

    @PutMapping("/{teamId}")
    public Result<String> updateTeam(@PathVariable Long teamId,
                                     @RequestBody Map<String, Object> teamData,
                                     HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            if (userId == null) {
                return Result.error("User not logged in");
            }

            String name = (String) teamData.get("name");
            String description = (String) teamData.get("description");
            teamWorkflowService.updateTeam(teamId, userId, name, description);
            return Result.success("Team updated");
        } catch (Exception e) {
            log.error("Failed to update team", e);
            return Result.error("Failed to update team: " + e.getMessage());
        }
    }

    @PutMapping("/{teamId}/members/{userId}")
    public Result<String> updatePlayerInfo(
            @PathVariable Long teamId,
            @PathVariable Long userId,
            @RequestBody Map<String, Object> playerData,
            HttpServletRequest request) {
        try {
            Long currentUserId = getCurrentUserId(request);
            if (currentUserId == null) {
                return Result.error("User not logged in");
            }

            String position = (String) playerData.get("position");
            Integer jerseyNumber = playerData.get("jerseyNumber") instanceof Number
                ? ((Number) playerData.get("jerseyNumber")).intValue() : null;

            teamWorkflowService.updateMember(teamId, userId, currentUserId, position, jerseyNumber);
            return Result.success("Member updated");
        } catch (Exception e) {
            log.error("Failed to update member info", e);
            return Result.error("Failed to update member info: " + e.getMessage());
        }
    }

    @PostMapping("/{teamId}/invite")
    public Result<String> invitePlayer(@PathVariable Long teamId,
                                       @RequestBody Map<String, Object> inviteData,
                                       HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            if (userId == null) {
                return Result.error("User not logged in");
            }

            Long invitedUserId = inviteData.get("userId") instanceof Number
                ? ((Number) inviteData.get("userId")).longValue() : null;
            String message = (String) inviteData.get("message");
            if (invitedUserId == null) {
                return Result.error("Invited user id is required");
            }

            teamWorkflowService.invitePlayer(teamId, userId, invitedUserId, message);
            return Result.success("Invitation sent");
        } catch (Exception e) {
            log.error("Failed to invite player", e);
            return Result.error("Failed to invite player: " + e.getMessage());
        }
    }

    @GetMapping("/users/search")
    public Result<Map<String, Object>> searchUserByUsername(@RequestParam String username,
                                                            HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            if (userId == null) {
                return Result.error("User not logged in");
            }
            if (username == null || username.trim().isEmpty()) {
                return Result.error("Username is required");
            }

            SysUser user = userService.findByUsername(username.trim());
            if (user == null) {
                return Result.error("User not found");
            }

            Map<String, Object> data = new java.util.HashMap<>();
            data.put("id", user.getId());
            data.put("username", user.getUsername());
            data.put("nickname", user.getNickname());
            data.put("avatar", user.getAvatar());
            return Result.success(data);
        } catch (Exception e) {
            log.error("Failed to search user", e);
            return Result.error("Failed to search user: " + e.getMessage());
        }
    }

    @GetMapping("/invitations/my")
    public Result<List<Map<String, Object>>> getMyInvitations(HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            if (userId == null) {
                return Result.error("User not logged in");
            }

            return Result.success(teamWorkflowService.getMyInvitations(userId));
        } catch (Exception e) {
            log.error("Failed to load invitations", e);
            return Result.error("Failed to load invitations: " + e.getMessage());
        }
    }

    @PostMapping("/invitations/{invitationId}/respond")
    public Result<String> respondInvitation(@PathVariable Long invitationId,
                                            @RequestBody Map<String, Object> responseData,
                                            HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            if (userId == null) {
                return Result.error("User not logged in");
            }

            Integer status = (Integer) responseData.get("status");
            if (status == null || (status != 1 && status != 2)) {
                return Result.error("Invalid response status");
            }

            teamWorkflowService.respondInvitation(invitationId, userId, status);
            return Result.success("Invitation processed");
        } catch (Exception e) {
            log.error("Failed to respond to invitation", e);
            return Result.error("Failed to respond to invitation: " + e.getMessage());
        }
    }
}
