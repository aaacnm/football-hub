package com.pjh.springboot.service.impl;

import com.pjh.springboot.entity.TeamMembership;
import com.pjh.springboot.mapper.TeamMembershipMapper;
import com.pjh.springboot.service.TeamMembershipService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 球队成员关系业务层处理
 *
 * @author PJH
 * @since 2024-12-20
 */
@Slf4j
@Service
public class TeamMembershipServiceImpl implements TeamMembershipService {

    @Autowired
    private TeamMembershipMapper teamMembershipMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * 查询球队成员关系
     *
     * @param id 球队成员关系主键
     * @return 球队成员关系
     */
    @Override
    public TeamMembership selectTeamMembershipById(Long id) {
        return teamMembershipMapper.selectTeamMembershipById(id);
    }

    /**
     * 查询球队成员关系列表
     *
     * @param teamMembership 球队成员关系
     * @return 球队成员关系
     */
    @Override
    public List<TeamMembership> selectTeamMembershipList(TeamMembership teamMembership) {
        return teamMembershipMapper.selectTeamMembershipList(teamMembership);
    }

    /**
     * 查询指定球队的成员列表
     *
     * @param teamId 球队ID
     * @return 成员列表
     */
    @Override
    public List<TeamMembership> selectMembersByTeamId(Long teamId) {
        return teamMembershipMapper.selectMembersByTeamId(teamId);
    }

    /**
     * 查询用户加入的球队列表
     *
     * @param userId 用户ID
     * @return 球队列表
     */
    @Override
    public List<TeamMembership> selectTeamsByUserId(Long userId) {
        return teamMembershipMapper.selectTeamsByUserId(userId);
    }

    /**
     * 新增球队成员关系
     *
     * @param teamMembership 球队成员关系
     * @return 结果
     */
    @Override
    public int insertTeamMembership(TeamMembership teamMembership) {
        return teamMembershipMapper.insertTeamMembership(teamMembership);
    }

    /**
     * 修改球队成员关系
     *
     * @param teamMembership 球队成员关系
     * @return 结果
     */
    @Override
    public int updateTeamMembership(TeamMembership teamMembership) {
        return teamMembershipMapper.updateTeamMembership(teamMembership);
    }

    /**
     * 批量删除球队成员关系
     *
     * @param ids 需要删除的球队成员关系主键
     * @return 结果
     */
    @Override
    public int deleteTeamMembershipByIds(Long[] ids) {
        return teamMembershipMapper.deleteTeamMembershipByIds(ids);
    }

    /**
     * 删除球队成员关系信息
     *
     * @param id 球队成员关系主键
     * @return 结果
     */
    @Override
    public int deleteTeamMembershipById(Long id) {
        return teamMembershipMapper.deleteTeamMembershipById(id);
    }

    /**
     * 申请加入球队
     *
     * @param teamId 球队ID
     * @param userId 用户ID
     * @param message 申请留言
     * @param position 位置
     * @param jerseyNumber 球衣号码
     * @return 结果
     */
    @Override
    public int applyJoinTeam(Long teamId, Long userId, String message, String position, Integer jerseyNumber) {
        // 检查是否已经是成员
        TeamMembership existing = teamMembershipMapper.selectByTeamIdAndUserId(teamId, userId);
        if (existing != null && existing.getStatus() == TeamMembership.STATUS_APPROVED) {
            return -1; // 已经是成员
        }

        // 如果有待处理的申请，更新申请信息
        if (existing != null && existing.getStatus() == TeamMembership.STATUS_PENDING) {
            existing.setMessage(message);
            existing.setPosition(position);
            existing.setJerseyNumber(jerseyNumber);
            return teamMembershipMapper.updateTeamMembership(existing);
        }

        // 创建新申请
        TeamMembership membership = new TeamMembership();
        membership.setTeamId(teamId);
        membership.setUserId(userId);
        membership.setCaptainUserId(userId); // 自己申请的，captain_id暂时设为自己，等队长审核时会更新
        membership.setPosition(position);
        membership.setJerseyNumber(jerseyNumber);
        membership.setMessage(message);
        membership.setStatus(TeamMembership.STATUS_PENDING);
        membership.setRole(TeamMembership.ROLE_MEMBER);
        membership.setApplyTime(LocalDateTime.now());

        return teamMembershipMapper.insertTeamMembership(membership);
    }

    /**
     * 审核加入申请
     *
     * @param applicationId 申请ID
     * @param captainUserId 队长ID
     * @param status 审核状态
     * @return 结果
     */
    @Override
    public int processApplication(Long applicationId, Long captainUserId, Integer status) {
        // 验证队长权限
        TeamMembership application = selectTeamMembershipById(applicationId);
        if (application == null) {
            return 0;
        }

        // 检查申请状态是否为待审核
        if (application.getStatus() != TeamMembership.STATUS_PENDING) {
            return -2; // 申请已处理
        }

        // 检查队长权限
        if (!isCaptain(application.getTeamId(), captainUserId)) {
            return -1; // 没有权限
        }

        // 更新申请状态
        application.setStatus(status);
        application.setCaptainUserId(captainUserId);
        application.setProcessTime(LocalDateTime.now());

        return teamMembershipMapper.updateApplicationStatus(applicationId, status, captainUserId);
    }

    /**
     * 离开球队
     *
     * @param teamId 球队ID
     * @param userId 用户ID
     * @param message 离开留言
     * @return 结果
     */
    @Override
    public int leaveTeam(Long teamId, Long userId, String message) {
        try {
            // 查询用户在球队中的所有记录
            List<TeamMembership> allMemberships = teamMembershipMapper.selectAllByTeamIdAndUserId(teamId, userId);
            if (allMemberships.isEmpty()) {
                log.warn("用户不是球队成员, teamId={}, userId={}", teamId, userId);
                return 0; // 不是成员
            }

            // 查找有效的成员记录和已离开的记录
            TeamMembership activeMembership = null;
            TeamMembership leftMembership = null;

            for (TeamMembership tm : allMemberships) {
                if (tm.getStatus() == TeamMembership.STATUS_APPROVED) {
                    if (activeMembership != null) {
                        // 如果发现多个活跃记录，记录警告并使用最新的
                        log.warn("发现多个活跃成员记录，使用ID最大的记录: teamId={}, userId={}, ids={}",
                                teamId, userId, allMemberships.stream()
                                        .filter(m -> m.getStatus() == TeamMembership.STATUS_APPROVED)
                                        .map(m -> m.getId().toString())
                                        .reduce((a, b) -> a + "," + b));
                    }
                    if (activeMembership == null || tm.getId() > activeMembership.getId()) {
                        activeMembership = tm;
                    }
                } else if (tm.getStatus() == TeamMembership.STATUS_LEFT) {
                    leftMembership = tm;
                }
            }

            if (activeMembership == null) {
                log.warn("用户没有有效的活跃记录, teamId={}, userId={}", teamId, userId);
                return 0; // 没有活跃记录
            }

            // 检查是否已存在离开状态的记录
            if (leftMembership != null) {
                // 如果已存在离开记录，更新它并删除活跃记录
                log.info("用户离开球队，发现已存在的离开记录，更新并删除活跃记录: teamId={}, userId={}, activeId={}, leftId={}",
                        teamId, userId, activeMembership.getId(), leftMembership.getId());

                // 更新已存在的离开记录
                leftMembership.setLeaveTime(LocalDateTime.now());
                leftMembership.setMessage(message != null ? message : "主动退出球队");
                int updateResult = teamMembershipMapper.updateTeamMembership(leftMembership);

                // 删除活跃记录
                int deleteResult = teamMembershipMapper.deleteTeamMembershipById(activeMembership.getId());

                log.info("离开球队操作完成: updateResult={}, deleteResult={}", updateResult, deleteResult);
                return updateResult > 0 ? updateResult : deleteResult;
            } else {
                // 如果不存在离开记录，安全地更新状态
                activeMembership.setStatus(TeamMembership.STATUS_LEFT);
                activeMembership.setLeaveTime(LocalDateTime.now());
                activeMembership.setMessage(message != null ? message : "主动退出球队");

                log.info("用户离开球队，更新活跃记录状态: teamId={}, userId={}, recordId={}",
                        teamId, userId, activeMembership.getId());

                int result = teamMembershipMapper.updateTeamMembership(activeMembership);
                log.info("离开球队操作结果: {}", result);
                return result;
            }
        } catch (Exception e) {
            log.error("用户离开球队时发生异常: teamId={}, userId={}, error={}", teamId, userId, e.getMessage(), e);
            throw new RuntimeException("离开球队失败: " + e.getMessage(), e);
        }
    }

    /**
     * 踢出队员
     *
     * @param teamId 球队ID
     * @param captainUserId 队长ID
     * @param memberId 队员ID
     * @return 结果
     */
    @Override
    public int removeMember(Long teamId, Long captainUserId, Long memberId, String reason) {
        try {
            // 检查队长权限
            if (!isCaptain(teamId, captainUserId)) {
                log.warn("用户 {} 尝试移除队员 {} 但没有队长权限, teamId={}", captainUserId, memberId, teamId);
                return -1; // 没有权限
            }

            // 先查询该用户的所有记录，检查是否有重复
            List<TeamMembership> allMemberships = teamMembershipMapper.selectAllByTeamIdAndUserId(teamId, memberId);
            if (allMemberships.isEmpty()) {
                log.warn("队员不存在, teamId={}, memberId={}", teamId, memberId);
                return -3; // 队员不存在
            }

            // 查找有效的成员记录（status = 1）
            TeamMembership activeMembership = null;
            TeamMembership leftMembership = null;

            for (TeamMembership tm : allMemberships) {
                if (tm.getStatus() == TeamMembership.STATUS_APPROVED) {
                    activeMembership = tm;
                } else if (tm.getStatus() == TeamMembership.STATUS_LEFT) {
                    leftMembership = tm;
                }
            }

            if (activeMembership == null) {
                if (leftMembership != null) {
                    log.warn("队员已经是已离开状态, teamId={}, memberId={}", teamId, memberId);
                } else {
                    log.warn("队员不是活跃状态, teamId={}, memberId={}, status={}",
                            teamId, memberId, allMemberships.get(0).getStatus());
                }
                return -3; // 队员状态不正确
            }

            // 队长不能踢出自己
            if (activeMembership.getRole() == TeamMembership.ROLE_CAPTAIN) {
                log.warn("队长尝试踢出自己, teamId={}, captainId={}", teamId, memberId);
                return -2; // 不能踢出队长
            }

            // 记录移除操作
            log.info("移除队员: teamId={}, memberId={}, reason={}", teamId, memberId, reason);

            // 检查是否已存在离开状态的记录
            if (leftMembership != null) {
                // 如果已存在离开记录，直接删除活跃记录，避免唯一键冲突
                log.info("发现已存在的离开记录，删除当前活跃记录以避免冲突: activeId={}, leftId={}",
                        activeMembership.getId(), leftMembership.getId());

                // 更新已存在的离开记录的信息
                leftMembership.setLeaveTime(LocalDateTime.now());
                leftMembership.setMessage(reason != null && !reason.trim().isEmpty() ? reason.trim() : "被队长移出球队");
                int updateResult = teamMembershipMapper.updateTeamMembership(leftMembership);

                // 删除活跃记录
                int deleteResult = teamMembershipMapper.deleteTeamMembershipById(activeMembership.getId());

                log.info("更新离开记录结果: {}, 删除活跃记录结果: {}", updateResult, deleteResult);
                return updateResult > 0 ? updateResult : deleteResult;
            } else {
                // 如果不存在离开记录，安全地更新状态
                activeMembership.setStatus(TeamMembership.STATUS_LEFT);
                activeMembership.setLeaveTime(LocalDateTime.now());
                activeMembership.setMessage(reason != null && !reason.trim().isEmpty() ? reason.trim() : "被队长移出球队");

                log.info("准备更新成员记录: id={}, status={}, leaveTime={}, message={}",
                        activeMembership.getId(), activeMembership.getStatus(), activeMembership.getLeaveTime(), activeMembership.getMessage());

                int result = teamMembershipMapper.updateTeamMembership(activeMembership);
                log.info("数据库更新结果: {}", result);
                if (result > 0) {
                    log.info("队员移除成功: teamId={}, memberId={}", teamId, memberId);
                } else {
                    log.error("队员移除失败: teamId={}, memberId={}", teamId, memberId);
                }
                return result;
            }
        } catch (Exception e) {
            log.error("移除成员时发生异常: teamId={}, captainUserId={}, memberId={}, error={}",
                    teamId, captainUserId, memberId, e.getMessage(), e);
            throw new RuntimeException("移除成员失败: " + e.getMessage(), e);
        }
    }

    /**
     * 检查用户是否是球队队长
     *
     * @param teamId 球队ID
     * @param userId 用户ID
     * @return 结果
     */
    @Override
    public boolean isCaptain(Long teamId, Long userId) {
        // 首先检查f_team_membership表中的记录
        boolean isMemberCaptain = teamMembershipMapper.isCaptain(teamId, userId);

        // 兼容性处理：如果f_team_membership中没有记录，检查f_team表的captain_id字段
        if (!isMemberCaptain) {
            String sql = "SELECT COUNT(*) FROM f_team WHERE id = ? AND captain_id = ? AND status = 1";
            Integer count = jdbcTemplate.queryForObject(sql, Integer.class, teamId, userId);
            if (count != null && count > 0) {
                // 自动在f_team_membership中创建队长记录
                log.info("自动创建队长记录: teamId={}, userId={}", teamId, userId);
                autoCreateCaptainRecord(teamId, userId);
                return true;
            }
        }

        return isMemberCaptain;
    }

    /**
     * 自动创建队长记录
     */
    private void autoCreateCaptainRecord(Long teamId, Long userId) {
        try {
            String insertSql = """
                INSERT IGNORE INTO f_team_membership
                (team_id, user_id, captain_user_id, role, status, apply_time, message)
                VALUES (?, ?, ?, 3, 1, NOW(), '系统自动创建的队长记录')
                """;
            jdbcTemplate.update(insertSql, teamId, userId, userId);
        } catch (Exception e) {
            log.error("自动创建队长记录失败: teamId={}, userId={}", teamId, userId, e);
        }
    }

    /**
     * 检查用户是否是球队成员
     *
     * @param teamId 球队ID
     * @param userId 用户ID
     * @return 结果
     */
    @Override
    public boolean isMember(Long teamId, Long userId) {
        return teamMembershipMapper.isMember(teamId, userId);
    }

    /**
     * 统计球队成员数量
     *
     * @param teamId 球队ID
     * @return 成员数量
     */
    @Override
    public int countMembersByTeamId(Long teamId) {
        return teamMembershipMapper.countMembersByTeamId(teamId);
    }
}