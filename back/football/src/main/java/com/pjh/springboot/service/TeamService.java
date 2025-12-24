package com.pjh.springboot.service;

import com.pjh.springboot.entity.Team;

import java.util.List;

/**
 * 球队业务接口
 *
 * @author PJH
 * @since 2024-12-20
 */
public interface TeamService {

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
     * 批量删除球队
     *
     * @param ids 需要删除的球队主键集合
     * @return 结果
     */
    int deleteTeamByIds(Long[] ids);

    /**
     * 删除球队信息
     *
     * @param id 球队主键
     * @return 结果
     */
    int deleteTeamById(Long id);

    /**
     * 解散球队（更新状态为解散，并删除相关成员记录）
     *
     * @param id 球队ID
     * @param captainId 队长ID
     * @return 结果
     */
    int dissolveTeam(Long id, Long captainId);

    /**
     * 检查球队名称是否唯一
     *
     * @param team 球队信息
     * @return 结果
     */
    boolean checkTeamNameUnique(Team team);
}