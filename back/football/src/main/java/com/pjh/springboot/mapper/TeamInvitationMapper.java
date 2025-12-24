package com.pjh.springboot.mapper;

import com.pjh.springboot.entity.TeamInvitation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 球队邀请Mapper接口
 *
 * @author PJH
 * @since 2024-12-20
 */
@Mapper
public interface TeamInvitationMapper {

    /**
     * 查询球队邀请
     *
     * @param id 球队邀请主键
     * @return 球队邀请
     */
    TeamInvitation selectTeamInvitationById(Long id);

    /**
     * 查询球队邀请列表
     *
     * @param teamInvitation 球队邀请
     * @return 球队邀请集合
     */
    List<TeamInvitation> selectTeamInvitationList(TeamInvitation teamInvitation);

    /**
     * 查询用户收到的邀请列表
     *
     * @param userId 用户ID
     * @return 邀请列表
     */
    List<TeamInvitation> selectInvitationsByUserId(Long userId);

    /**
     * 查询球队发送的邀请列表
     *
     * @param teamId 球队ID
     * @return 邀请列表
     */
    List<TeamInvitation> selectInvitationsByTeamId(Long teamId);

    /**
     * 查询指定邀请码的邀请
     *
     * @param invitationCode 邀请码
     * @return 邀请
     */
    TeamInvitation selectByInvitationCode(String invitationCode);

    /**
     * 新增球队邀请
     *
     * @param teamInvitation 球队邀请
     * @return 结果
     */
    int insertTeamInvitation(TeamInvitation teamInvitation);

    /**
     * 修改球队邀请
     *
     * @param teamInvitation 球队邀请
     * @return 结果
     */
    int updateTeamInvitation(TeamInvitation teamInvitation);

    /**
     * 删除球队邀请
     *
     * @param id 球队邀请主键
     * @return 结果
     */
    int deleteTeamInvitationById(Long id);

    /**
     * 批量删除球队邀请
     *
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    int deleteTeamInvitationByIds(Long[] ids);

    /**
     * 响应邀请
     *
     * @param id 邀请ID
     * @param status 状态
     * @param respondTime 响应时间
     * @return 结果
     */
    int updateInvitationStatus(@Param("id") Long id, @Param("status") Integer status, @Param("respondTime") java.time.LocalDateTime respondTime);

    /**
     * 将过期的邀请标记为过期
     *
     * @return 结果
     */
    int markExpiredInvitations();

    /**
     * 检查是否已存在待处理的邀请
     *
     * @param teamId 球队ID
     * @param invitedUserId 被邀请用户ID
     * @return 存在数量
     */
    int countPendingInvitation(@Param("teamId") Long teamId, @Param("invitedUserId") Long invitedUserId);

    /**
     * 删除指定球队和用户的所有邀请
     *
     * @param teamId 球队ID
     * @param userId 用户ID
     * @return 结果
     */
    int deleteInvitationsByTeamIdAndUserId(@Param("teamId") Long teamId, @Param("userId") Long userId);
}