package com.pjh.springboot.service.impl;

import com.pjh.springboot.entity.SysUser;
import com.pjh.springboot.entity.Team;
import com.pjh.springboot.entity.TeamInvitation;
import com.pjh.springboot.entity.TeamMembership;
import com.pjh.springboot.mapper.RegistrationMapper;
import com.pjh.springboot.mapper.SysUserMapper;
import com.pjh.springboot.mapper.TeamInvitationMapper;
import com.pjh.springboot.mapper.TeamMapper;
import com.pjh.springboot.mapper.TeamMembershipMapper;
import com.pjh.springboot.service.TeamWorkflowService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class TeamWorkflowServiceImpl implements TeamWorkflowService {

    private final TeamMapper teamMapper;
    private final TeamMembershipMapper teamMembershipMapper;
    private final TeamInvitationMapper teamInvitationMapper;
    private final RegistrationMapper registrationMapper;
    private final SysUserMapper sysUserMapper;

    @Override
    public List<Map<String, Object>> listApprovedTeams() {
        List<Map<String, Object>> rows = teamMapper.selectApprovedTeams();
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            result.add(mapTeamRow(row));
        }
        return result;
    }

    @Override
    public List<Map<String, Object>> listUserTeams(Long userId) {
        List<Map<String, Object>> created = teamMapper.selectTeamsCreatedByUser(userId);
        List<Map<String, Object>> joined = teamMapper.selectTeamsJoinedByUser(userId, userId);

        List<Map<String, Object>> result = new ArrayList<>();
        for (Map<String, Object> row : created) {
            result.add(mapTeamRow(row));
        }
        for (Map<String, Object> row : joined) {
            result.add(mapTeamRow(row));
        }
        return result;
    }

    @Override
    public List<Map<String, Object>> listPendingTeamApplications(Long adminUserId) {
        SysUser user = sysUserMapper.findById(adminUserId);
        if (user == null || user.getRole() == null || user.getRole() != 1) {
            throw new IllegalStateException("Only admin can view pending team applications");
        }

        List<Map<String, Object>> rows = teamMapper.selectPendingTeamApplications();
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", row.get("id"));
            item.put("name", row.get("name"));
            item.put("description", row.get("description"));
            item.put("logo", row.get("logo"));
            item.put("maxPlayers", row.get("max_players"));
            item.put("joinMethod", row.get("join_method"));
            item.put("reviewStatus", row.get("review_status"));
            item.put("reviewTime", row.get("review_time"));
            item.put("reviewMessage", row.get("review_message"));
            item.put("applyReason", row.get("apply_reason"));
            item.put("createTime", row.get("create_time"));
            item.put("captainNickname", row.get("captainNickname"));
            item.put("captain_username", row.get("captain_username"));
            item.put("captain_mobile", row.get("captain_mobile"));
            item.put("reviewerNickname", row.get("reviewerNickname"));
            result.add(item);
        }
        return result;
    }

    @Override
    public void reviewTeamApplication(Long teamId, Integer reviewStatus, String reviewMessage, Long reviewerId) {
        Map<String, Object> team = teamMapper.selectTeamBasicById(teamId);
        if (team == null) {
            throw new IllegalStateException("Team application not found");
        }

        Integer currentStatus = asInteger(team.get("status"));
        Integer viceCaptainCount = asInteger(team.get("vice_captain_count"));
        if (currentStatus == null || currentStatus != 0 || (viceCaptainCount != null && viceCaptainCount != 0)) {
            throw new IllegalStateException("Team application not found");
        }

        int newStatus = reviewStatus == 1 ? 1 : 0;
        int updated = teamMapper.updateTeamReview(
            teamId,
            newStatus,
            reviewStatus,
            reviewerId,
            reviewMessage,
            reviewStatus == 1 ? 1 : 0
        );
        if (updated <= 0) {
            throw new IllegalStateException("Review failed");
        }
    }

    @Override
    public void createTeam(Long userId, String name, String description, String logo) {
        int count = teamMapper.checkTeamNameUnique(name, null);
        if (count > 0) {
            throw new IllegalStateException("Team name already exists");
        }

        Team team = new Team();
        team.setName(name);
        team.setDescription(description);
        team.setLogo(logo);
        team.setCaptainId(userId);
        team.setStatus(0);
        team.setViceCaptainCount(0);
        team.setMaxPlayers(30);
        team.setCurrentPlayers(0);

        teamMapper.insertTeam(team);
    }

    @Override
    public void applyJoinTeam(Long teamId, Long userId, Map<String, Object> applyData) {
        Map<String, Object> team = teamMapper.selectTeamBasicById(teamId);
        if (team == null) {
            throw new IllegalStateException("Team not found or not approved");
        }
        Integer status = asInteger(team.get("status"));
        Integer viceCaptainCount = asInteger(team.get("vice_captain_count"));
        if (status == null || status != 1 || viceCaptainCount == null || viceCaptainCount != 1) {
            throw new IllegalStateException("Team not found or not approved");
        }

        TeamMembership existing = teamMembershipMapper.selectByTeamIdAndUserId(teamId, userId);
        if (existing != null && existing.getStatus() != null && existing.getStatus() == 1) {
            throw new IllegalStateException("Already a team member");
        }

        String message = (String) applyData.get("message");
        String position = (String) applyData.get("position");
        Integer jerseyNumber = applyData.get("jerseyNumber") instanceof Number
            ? ((Number) applyData.get("jerseyNumber")).intValue() : null;

        if (existing != null && existing.getStatus() != null && existing.getStatus() == 0) {
            teamMembershipMapper.updatePendingApplication(existing.getId(), message, position, jerseyNumber);
            return;
        }

        TeamMembership membership = new TeamMembership();
        membership.setTeamId(teamId);
        membership.setUserId(userId);
        membership.setCaptainUserId(asLong(team.get("captain_id")));
        membership.setPosition(position);
        membership.setJerseyNumber(jerseyNumber);
        membership.setMessage(message);
        membership.setStatus(0);
        membership.setRole(1);
        teamMembershipMapper.insertTeamMembership(membership);
    }

    @Override
    public Map<String, Object> getTeamDetail(Long teamId) {
        Map<String, Object> row = teamMapper.selectTeamDetailById(teamId);
        if (row == null) {
            throw new IllegalStateException("Team not found");
        }

        Map<String, Object> result = new HashMap<>();
        result.put("id", row.get("id"));
        result.put("name", row.get("name"));
        result.put("description", row.get("description"));
        result.put("captainId", row.get("captain_id"));
        result.put("captainName", row.get("captain_name"));
        result.put("captainNickname", row.get("captain_nickname"));
        result.put("maxPlayers", row.get("max_players"));
        result.put("createTime", row.get("create_time"));
        result.put("status", row.get("status"));

        List<Map<String, Object>> members = buildMembersWithCaptain(row);
        result.put("memberCount", members.size());
        result.put("members", members);
        return result;
    }

    @Override
    public void dissolveTeam(Long teamId, Long userId) {
        Map<String, Object> team = teamMapper.selectTeamBasicById(teamId);
        if (team == null) {
            throw new IllegalStateException("Team not found or already dissolved");
        }
        if (!userId.equals(asLong(team.get("captain_id")))) {
            throw new IllegalStateException("Only captain can dissolve the team");
        }

        teamMapper.updateTeamStatus(teamId, 0);
        teamMembershipMapper.updateMembershipStatusByTeam(teamId, 3, " | Team dissolved");
        registrationMapper.updateStatusByTeamId(teamId, 3, " | team dissolved");
    }

    @Override
    public void leaveTeam(Long teamId, Long userId, String message) {
        Map<String, Object> team = teamMapper.selectTeamBasicById(teamId);
        if (team == null) {
            throw new IllegalStateException("Team not found");
        }
        if (userId.equals(asLong(team.get("captain_id")))) {
            throw new IllegalStateException("Captain must dissolve the team instead of leaving");
        }

        int updated = teamMembershipMapper.updateMembershipStatus(teamId, userId, 3, message);
        if (updated == 0) {
            throw new IllegalStateException("Not a team member");
        }
        teamMapper.decrementCurrentPlayers(teamId);
    }

    @Override
    public List<Map<String, Object>> getTeamMembers(Long teamId, Long userId) {
        Map<String, Object> team = teamMapper.selectTeamBasicById(teamId);
        if (team == null) {
            throw new IllegalStateException("Team not found");
        }

        Long captainId = asLong(team.get("captain_id"));
        if (!userId.equals(captainId)) {
            Boolean isMember = teamMembershipMapper.isMember(teamId, userId);
            if (isMember == null || !isMember) {
                throw new IllegalStateException("No permission to view members");
            }
        }

        return buildMembersWithCaptain(team);
    }

    @Override
    public List<Map<String, Object>> getPendingApplications(Long teamId, Long userId) {
        Map<String, Object> team = teamMapper.selectTeamBasicById(teamId);
        if (team == null) {
            throw new IllegalStateException("Team not found");
        }
        if (!userId.equals(asLong(team.get("captain_id")))) {
            throw new IllegalStateException("Only captain can view applications");
        }

        return teamMembershipMapper.selectPendingApplicationsWithUser(teamId);
    }

    @Override
    public void processApplication(Long teamId, Long applicationId, Integer status, Long userId) {
        Map<String, Object> team = teamMapper.selectTeamBasicById(teamId);
        if (team == null) {
            throw new IllegalStateException("Team not found");
        }
        if (!userId.equals(asLong(team.get("captain_id")))) {
            throw new IllegalStateException("Only captain can process applications");
        }

        TeamMembership application = teamMembershipMapper.selectTeamMembershipById(applicationId);
        if (application == null || !teamId.equals(application.getTeamId()) || application.getStatus() == null || application.getStatus() != 0) {
            throw new IllegalStateException("Application not found or already processed");
        }

        teamMembershipMapper.updateApplicationStatus(applicationId, status, userId);
        if (status == 1) {
            teamMapper.incrementCurrentPlayers(teamId);
        }
    }

    @Override
    public void removeMember(Long teamId, Long memberId, Long userId, String reason) {
        Map<String, Object> team = teamMapper.selectTeamBasicById(teamId);
        if (team == null) {
            throw new IllegalStateException("Team not found");
        }
        if (!userId.equals(asLong(team.get("captain_id")))) {
            throw new IllegalStateException("Only captain can remove members");
        }
        if (userId.equals(memberId)) {
            throw new IllegalStateException("Captain cannot remove self");
        }

        int updated = teamMembershipMapper.updateMembershipStatus(teamId, memberId, 3, reason);
        if (updated == 0) {
            throw new IllegalStateException("Member not found in team");
        }
        teamMapper.decrementCurrentPlayers(teamId);
    }

    @Override
    public void updateTeam(Long teamId, Long userId, String name, String description) {
        Map<String, Object> team = teamMapper.selectTeamBasicById(teamId);
        if (team == null) {
            throw new IllegalStateException("Team not found");
        }
        if (!userId.equals(asLong(team.get("captain_id")))) {
            throw new IllegalStateException("Only captain can update team");
        }

        teamMapper.updateTeamBasic(teamId, name, description);
    }

    @Override
    public void updateMember(Long teamId, Long userId, Long currentUserId, String position, Integer jerseyNumber) {
        Map<String, Object> team = teamMapper.selectTeamBasicById(teamId);
        if (team == null) {
            throw new IllegalStateException("Team not found");
        }
        Long captainId = asLong(team.get("captain_id"));
        boolean isCaptain = currentUserId.equals(captainId);
        boolean isSelfUpdate = currentUserId.equals(userId);
        if (!isCaptain && !isSelfUpdate) {
            throw new IllegalStateException("Only captain can update member info");
        }
        if (isSelfUpdate && !isCaptain) {
            Boolean isMember = teamMembershipMapper.isMember(teamId, currentUserId);
            if (isMember == null || !isMember) {
                throw new IllegalStateException("Not a team member");
            }
        }

        int updated = teamMembershipMapper.updateMemberPosition(teamId, userId, position, jerseyNumber);
        if (updated == 0) {
            throw new IllegalStateException("Member not found in team");
        }
    }

    @Override
    public void invitePlayer(Long teamId, Long userId, Long invitedUserId, String message) {
        Map<String, Object> team = teamMapper.selectTeamBasicById(teamId);
        if (team == null) {
            throw new IllegalStateException("Team not found");
        }
        if (!userId.equals(asLong(team.get("captain_id")))) {
            throw new IllegalStateException("Only captain can invite players");
        }

        Boolean isMember = teamMembershipMapper.isMember(teamId, invitedUserId);
        if (isMember != null && isMember) {
            throw new IllegalStateException("User is already a member");
        }

        int pending = teamInvitationMapper.countPendingInvitation(teamId, invitedUserId);
        if (pending > 0) {
            throw new IllegalStateException("Pending invitation already exists");
        }

        TeamInvitation invitation = new TeamInvitation();
        invitation.setTeamId(teamId);
        invitation.setCaptainUserId(userId);
        invitation.setInvitedUserId(invitedUserId);
        invitation.setInvitationCode(UUID.randomUUID().toString().replace("-", "").substring(0, 12));
        invitation.setMessage(message);

        teamInvitationMapper.insertTeamInvitation(invitation);
    }

    @Override
    public List<Map<String, Object>> getMyInvitations(Long userId) {
        List<TeamInvitation> invitations = teamInvitationMapper.selectInvitationsByUserId(userId);
        List<Map<String, Object>> result = new ArrayList<>();
        for (TeamInvitation invitation : invitations) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", invitation.getId());
            item.put("teamId", invitation.getTeamId());
            item.put("captainUserId", invitation.getCaptainUserId());
            item.put("invitedUserId", invitation.getInvitedUserId());
            item.put("invitationCode", invitation.getInvitationCode());
            item.put("message", invitation.getMessage());
            item.put("status", invitation.getStatus());
            item.put("sentTime", invitation.getSentTime());
            item.put("respondTime", invitation.getRespondTime());
            item.put("expireTime", invitation.getExpireTime());
            item.put("createTime", invitation.getCreateTime());
            item.put("captainNickname", invitation.getCaptainNickname());
            item.put("invitedNickname", invitation.getInvitedNickname());
            item.put("teamName", invitation.getTeamName());
            result.add(item);
        }
        return result;
    }

    @Override
    public void respondInvitation(Long invitationId, Long userId, Integer status) {
        TeamInvitation invitation = teamInvitationMapper.selectTeamInvitationById(invitationId);
        if (invitation == null || invitation.getInvitedUserId() == null || !invitation.getInvitedUserId().equals(userId)) {
            throw new IllegalStateException("Invitation not found");
        }
        if (invitation.getStatus() == null || invitation.getStatus() != 0) {
            throw new IllegalStateException("Invitation already processed");
        }

        teamInvitationMapper.updateInvitationStatus(invitationId, status, java.time.LocalDateTime.now());
        if (status == 1) {
            Boolean isMember = teamMembershipMapper.isMember(invitation.getTeamId(), userId);
            if (isMember == null || !isMember) {
                TeamMembership membership = new TeamMembership();
                membership.setTeamId(invitation.getTeamId());
                membership.setUserId(userId);
                membership.setCaptainUserId(invitation.getCaptainUserId());
                membership.setStatus(1);
                membership.setRole(1);
                teamMembershipMapper.insertTeamMembership(membership);
                teamMapper.incrementCurrentPlayers(invitation.getTeamId());
            }
        }
    }

    private Map<String, Object> mapTeamRow(Map<String, Object> row) {
        Map<String, Object> teamInfo = new HashMap<>();
        int baseCount = 0;
        Integer memberCount = asInteger(row.get("member_count"));
        if (memberCount != null) {
            baseCount = memberCount;
        }
        teamInfo.put("id", row.get("id"));
        teamInfo.put("name", row.get("name"));
        teamInfo.put("description", row.get("description"));
        teamInfo.put("captainId", row.get("captain_id"));
        teamInfo.put("captainName", row.get("captain_name"));
        teamInfo.put("captainNickname", row.get("captain_nickname"));
        teamInfo.put("memberCount", baseCount);
        teamInfo.put("userRole", row.get("user_role"));
        teamInfo.put("maxPlayers", row.get("max_players"));
        teamInfo.put("createTime", row.get("create_time"));
        teamInfo.put("status", row.get("status"));
        return teamInfo;
    }

    private List<Map<String, Object>> buildMembersWithCaptain(Map<String, Object> teamRow) {
        Long teamId = asLong(teamRow.get("id"));
        Long captainId = asLong(teamRow.get("captain_id"));

        List<Map<String, Object>> result = new ArrayList<>();
        boolean hasCaptain = false;
        Map<Long, Map<String, Object>> memberByUserId = new HashMap<>();

        if (teamId != null) {
            List<Map<String, Object>> members = teamMembershipMapper.selectActiveMembersWithUser(teamId);
            for (Map<String, Object> member : members) {
                Long memberUserId = asLong(member.get("userId"));
                if (memberUserId == null) {
                    memberUserId = asLong(member.get("user_id"));
                }
                Integer role = asInteger(member.get("role"));
                if (role != null) {
                    if (role == 3) {
                        member.put("roleText", "Captain");
                        hasCaptain = true;
                    } else if (role == 2) {
                        member.put("roleText", "Vice Captain");
                    } else {
                        member.put("roleText", "Member");
                    }
                } else {
                    member.put("roleText", "Member");
                }
                if (memberUserId != null && memberUserId.equals(captainId)) {
                    hasCaptain = true;
                }
                if (memberUserId != null) {
                    Map<String, Object> existing = memberByUserId.get(memberUserId);
                    if (existing == null) {
                        memberByUserId.put(memberUserId, member);
                    } else {
                        Integer existingRole = asInteger(existing.get("role"));
                        Integer currentRole = asInteger(member.get("role"));
                        if ((currentRole != null && currentRole == 3) || (existingRole == null)) {
                            memberByUserId.put(memberUserId, member);
                        }
                    }
                } else {
                    result.add(member);
                }
            }
        }

        result.addAll(memberByUserId.values());

        if (!hasCaptain && captainId != null) {
            SysUser captain = sysUserMapper.findById(captainId);
            if (captain != null) {
                Map<String, Object> captainData = new HashMap<>();
                captainData.put("id", null);
                captainData.put("userId", captain.getId());
                captainData.put("user_id", captain.getId());
                captainData.put("username", captain.getUsername());
                captainData.put("userNickname", captain.getNickname());
                captainData.put("mobile", captain.getMobile());
                captainData.put("role", 3);
                captainData.put("status", 1);
                captainData.put("position", null);
                captainData.put("jerseyNumber", null);
                captainData.put("joinTime", teamRow.get("create_time"));
                captainData.put("applyTime", teamRow.get("create_time"));
                captainData.put("apply_time", teamRow.get("create_time"));
                captainData.put("roleText", "Captain");
                result.add(captainData);
            }
        }

        return result;
    }

    private Integer asInteger(Object value) {
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        return null;
    }

    private Long asLong(Object value) {
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        return null;
    }
}
