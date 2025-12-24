package com.pjh.springboot.service;

import com.pjh.springboot.entity.TeamMembership;

import java.util.List;

/**
 * 球队成员关系业务接口
 *
 * @author PJH
 * @since 2024-12-20
 */
public interface TeamMembershipService {

    /**
     * 查询球队成员关系
     *
     * @param id 球队成员关系主键
     * @return 球队成员关系
     */
    TeamMembership selectTeamMembershipById(Long id);

    /**
     * 查询球队成员关系列表
     *
     * @param teamMembership 球队成员关系
     * @return 球队成员关系集合
     */
    List<TeamMembership> selectTeamMembershipList(TeamMembership teamMembership);

    /**
     * 查询指定球队的成员列表
     *
     * @param teamId 球队ID
     * @return 成员列表
     */
    List<TeamMembership> selectMembersByTeamId(Long teamId);

    /**
     * 查询用户加入的球队列表
     *
     * @param userId 用户ID
     * @return 球队列表
     */
    List<TeamMembership> selectTeamsByUserId(Long userId);

    /**
     * 新增球队成员申请
     *
     * @param teamMembership 球队成员关系
     * @return 结果
     */
    int insertTeamMembership(TeamMembership teamMembership);

    /**
     * 修改球队成员关系
     *
     * @param teamMembership 球队成员关系
     * @return 结果
     */
    int updateTeamMembership(TeamMembership teamMembership);

    /**
     * 批量删除球队成员关系
     *
     * @param ids 需要删除的球队成员关系主键集合
     * @return 结果
     */
    int deleteTeamMembershipByIds(Long[] ids);

    /**
     * 删除球队成员关系信息
     *
     * @param id 球队成员关系主键
     * @return 结果
     */
    int deleteTeamMembershipById(Long id);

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
    int applyJoinTeam(Long teamId, Long userId, String message, String position, Integer jerseyNumber);

    /**
     * 审核加入申请
     *
     * @param applicationId 申请ID
     * @param captainUserId 队长ID
     * @param status 审核状态
     * @return 结果
     */
    int processApplication(Long applicationId, Long captainUserId, Integer status);

    /**
     * 离开球队
     *
     * @param teamId 球队ID
     * @param userId 用户ID
     * @param message 离开留言
     * @return 结果
     */
    int leaveTeam(Long teamId, Long userId, String message);

    /**
     * 踢出队员
     *
     * @param teamId 球队ID
     * @param captainUserId 队长ID
     * @param memberId 队员ID
     * @param reason 移除原因
     * @return 结果
     */
    int removeMember(Long teamId, Long captainUserId, Long memberId, String reason);

    /**
     * 检查用户是否是球队队长
     *
     * @param teamId 球队ID
     * @param userId 用户ID
     * @return 结果
     */
    boolean isCaptain(Long teamId, Long userId);

    /**
     * 检查用户是否是球队成员
     *
     * @param teamId 球队ID
     * @param userId 用户ID
     * @return 结果
     */
    boolean isMember(Long teamId, Long userId);

    /**
     * 统计球队成员数量
     *
     * @param teamId 球队ID
     * @return 成员数量
     */
    int countMembersByTeamId(Long teamId);
}