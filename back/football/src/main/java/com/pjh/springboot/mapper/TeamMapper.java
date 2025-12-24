package com.pjh.springboot.mapper;

import com.pjh.springboot.entity.Team;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 球队Mapper接口
 *
 * @author PJH
 * @since 2024-12-20
 */
@Mapper
public interface TeamMapper {

    /**
     * 查询球队
     *
     * @param id 球队主键
     * @return 球队
     */
    Team selectTeamById(Long id);

    /**
     * 查询球队列表
     *
     * @param team 球队
     * @return 球队集合
     */
    List<Team> selectTeamList(Team team);

    /**
     * 查询用户创建的球队列表
     *
     * @param captainId 队长用户ID
     * @return 球队列表
     */
    List<Team> selectTeamsByCaptainId(Long captainId);

    /**
     * 新增球队
     *
     * @param team 球队
     * @return 结果
     */
    int insertTeam(Team team);

    /**
     * 修改球队
     *
     * @param team 球队
     * @return 结果
     */
    int updateTeam(Team team);

    /**
     * 删除球队
     *
     * @param id 球队主键
     * @return 结果
     */
    int deleteTeamById(Long id);

    /**
     * 批量删除球队
     *
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    int deleteTeamByIds(Long[] ids);

    /**
     * 统计球队总数
     *
     * @param team 球队
     * @return 球队数量
     */
    int countTeam(Team team);

    /**
     * 检查球队名称是否存在
     *
     * @param name 球队名称
     * @param excludeId 排除的球队ID
     * @return 存在数量
     */
    int checkTeamNameUnique(@Param("name") String name, @Param("excludeId") Long excludeId);

    List<Map<String, Object>> selectApprovedTeams();

    List<Map<String, Object>> selectTeamsCreatedByUser(@Param("captainId") Long captainId);

    List<Map<String, Object>> selectTeamsJoinedByUser(@Param("userId") Long userId, @Param("captainId") Long captainId);

    Map<String, Object> selectTeamDetailById(@Param("teamId") Long teamId);

    Map<String, Object> selectTeamBasicById(@Param("teamId") Long teamId);

    int updateTeamReview(@Param("teamId") Long teamId,
                         @Param("status") Integer status,
                         @Param("reviewStatus") Integer reviewStatus,
                         @Param("reviewerId") Long reviewerId,
                         @Param("reviewMessage") String reviewMessage,
                         @Param("viceCaptainCount") Integer viceCaptainCount);

    int updateTeamStatus(@Param("teamId") Long teamId, @Param("status") Integer status);

    int updateTeamBasic(@Param("teamId") Long teamId,
                        @Param("name") String name,
                        @Param("description") String description);

    int incrementCurrentPlayers(@Param("teamId") Long teamId);

    int decrementCurrentPlayers(@Param("teamId") Long teamId);

    List<Map<String, Object>> selectPendingTeamApplications();

  }
