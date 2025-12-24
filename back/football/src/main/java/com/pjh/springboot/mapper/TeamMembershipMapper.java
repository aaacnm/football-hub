package com.pjh.springboot.mapper;

import com.pjh.springboot.entity.TeamMembership;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 球队成员关系Mapper接口
 *
 * @author PJH
 * @since 2024-12-20
 */
@Mapper
public interface TeamMembershipMapper {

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
     * 查询用户在球队中的关系
     *
     * @param teamId 球队ID
     * @param userId 用户ID
     * @return 球队成员关系
     */
    TeamMembership selectByTeamIdAndUserId(@Param("teamId") Long teamId, @Param("userId") Long userId);

    /**
     * 查询用户在球队中的所有关系记录
     *
     * @param teamId 球队ID
     * @param userId 用户ID
     * @return 所有球队成员关系
     */
    List<TeamMembership> selectAllByTeamIdAndUserId(@Param("teamId") Long teamId, @Param("userId") Long userId);

    /**
     * 新增球队成员关系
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
     * 移除成员（专用更新方法）
     *
     * @param teamMembership 球队成员关系
     * @return 结果
     */
    int removeMember(TeamMembership teamMembership);

    /**
     * 删除球队成员关系
     *
     * @param id 球队成员关系主键
     * @return 结果
     */
    int deleteTeamMembershipById(Long id);

    /**
     * 批量删除球队成员关系
     *
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    int deleteTeamMembershipByIds(Long[] ids);

    /**
     * 审核申请
     *
     * @param id 申请ID
     * @param status 状态
     * @param captainUserId 处理人（队长）ID
     * @return 结果
     */
    int updateApplicationStatus(@Param("id") Long id, @Param("status") Integer status, @Param("captainUserId") Long captainUserId);

    /**
     * 统计球队成员数量
     *
     * @param teamId 球队ID
     * @return 成员数量
     */
    int countMembersByTeamId(Long teamId);

    /**
     * 统计用户加入的球队数量
     *
     * @param userId 用户ID
     * @return 球队数量
     */
    int countTeamsByUserId(Long userId);

    /**
     * 检查用户是否是球队队长
     *
     * @param teamId 球队ID
     * @param userId 用户ID
     * @return 是/否
     */
    boolean isCaptain(@Param("teamId") Long teamId, @Param("userId") Long userId);

    /**
     * 检查用户是否是球队成员（包括队长）
     *
     * @param teamId 球队ID
     * @param userId 用户ID
     * @return 是/否
     */
    boolean isMember(@Param("teamId") Long teamId, @Param("userId") Long userId);

    List<Map<String, Object>> selectActiveMembersWithUser(@Param("teamId") Long teamId);

    List<Map<String, Object>> selectPendingApplicationsWithUser(@Param("teamId") Long teamId);

    int updateMembershipStatus(@Param("teamId") Long teamId,
                               @Param("userId") Long userId,
                               @Param("status") Integer status,
                               @Param("message") String message);

    int updateMembershipStatusByTeam(@Param("teamId") Long teamId,
                                     @Param("status") Integer status,
                                     @Param("message") String message);

    int updateMemberPosition(@Param("teamId") Long teamId,
                             @Param("userId") Long userId,
                             @Param("position") String position,
                             @Param("jerseyNumber") Integer jerseyNumber);

    int updatePendingApplication(@Param("id") Long id,
                                 @Param("message") String message,
                                 @Param("position") String position,
                                 @Param("jerseyNumber") Integer jerseyNumber);
}
