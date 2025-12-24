package com.pjh.springboot.service;

import java.util.List;
import java.util.Map;

public interface TeamWorkflowService {

    List<Map<String, Object>> listApprovedTeams();

    List<Map<String, Object>> listUserTeams(Long userId);

    List<Map<String, Object>> listPendingTeamApplications(Long adminUserId);

    void reviewTeamApplication(Long teamId, Integer reviewStatus, String reviewMessage, Long reviewerId);

    void createTeam(Long userId, String name, String description, String logo);

    void applyJoinTeam(Long teamId, Long userId, Map<String, Object> applyData);

    Map<String, Object> getTeamDetail(Long teamId);

    void dissolveTeam(Long teamId, Long userId);

    void leaveTeam(Long teamId, Long userId, String message);

    List<Map<String, Object>> getTeamMembers(Long teamId, Long userId);

    List<Map<String, Object>> getPendingApplications(Long teamId, Long userId);

    void processApplication(Long teamId, Long applicationId, Integer status, Long userId);

    void removeMember(Long teamId, Long memberId, Long userId, String reason);

    void updateTeam(Long teamId, Long userId, String name, String description);

    void updateMember(Long teamId, Long userId, Long currentUserId, String position, Integer jerseyNumber);

    void invitePlayer(Long teamId, Long userId, Long invitedUserId, String message);

    List<Map<String, Object>> getMyInvitations(Long userId);

    void respondInvitation(Long invitationId, Long userId, Integer status);
}
