package com.pjh.springboot.service.impl;

import com.pjh.springboot.entity.Team;
import com.pjh.springboot.mapper.TeamMapper;
import com.pjh.springboot.service.TeamService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 球队业务层处理
 *
 * @author PJH
 * @since 2024-12-20
 */
@Slf4j
@Service
public class TeamServiceImpl implements TeamService {

    @Autowired
    private TeamMapper teamMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * 查询球队
     *
     * @param id 球队主键
     * @return 球队
     */
    @Override
    public Team selectTeamById(Long id) {
        return teamMapper.selectTeamById(id);
    }

    /**
     * 查询球队列表
     *
     * @param team 球队
     * @return 球队
     */
    @Override
    public List<Team> selectTeamList(Team team) {
        return teamMapper.selectTeamList(team);
    }

    /**
     * 查询用户创建的球队列表
     *
     * @param captainId 队长用户ID
     * @return 球队列表
     */
    @Override
    public List<Team> selectTeamsByCaptainId(Long captainId) {
        return teamMapper.selectTeamsByCaptainId(captainId);
    }

    /**
     * 新增球队
     *
     * @param team 球队
     * @return 结果
     */
    @Override
    public int insertTeam(Team team) {
        // 设置默认值
        if (team.getStatus() == null) {
            team.setStatus(1); // 默认正常状态
        }
        if (team.getCurrentPlayers() == null) {
            team.setCurrentPlayers(0); // 初始成员数为0
        }
        if (team.getMaxPlayers() == null) {
            team.setMaxPlayers(30); // 默认最大30人
        }
        if (team.getCaptainCount() == null) {
            team.setCaptainCount(1); // 默认1个队长
        }
        if (team.getViceCaptainCount() == null) {
            team.setViceCaptainCount(0); // 默认0个副队长
        }
        if (team.getJoinMethod() == null) {
            team.setJoinMethod(1); // 默认邀请制
        }

        return teamMapper.insertTeam(team);
    }

    /**
     * 修改球队
     *
     * @param team 球队
     * @return 结果
     */
    @Override
    public int updateTeam(Team team) {
        return teamMapper.updateTeam(team);
    }

    /**
     * 批量删除球队
     *
     * @param ids 需要删除的球队主键
     * @return 结果
     */
    @Override
    public int deleteTeamByIds(Long[] ids) {
        return teamMapper.deleteTeamByIds(ids);
    }

    /**
     * 删除球队信息
     *
     * @param id 球队主键
     * @return 结果
     */
    @Override
    public int deleteTeamById(Long id) {
        return teamMapper.deleteTeamById(id);
    }

    /**
     * 解散球队（更新状态为解散，并删除相关成员记录）
     *
     * @param id 球队ID
     * @param captainId 队长ID
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int dissolveTeam(Long id, Long captainId) {
        try {
            // 1. 更新球队状态为解散
            String updateTeamSql = "UPDATE f_team SET status = 0, update_time = NOW() WHERE id = ? AND captain_id = ?";
            int teamResult = jdbcTemplate.update(updateTeamSql, id, captainId);

            if (teamResult == 0) {
                return 0; // 球队不存在或不是队长
            }

            // 2. 删除所有成员记录（包括队长）
            String deleteMembershipSql = "DELETE FROM f_team_membership WHERE team_id = ?";
            int membershipResult = jdbcTemplate.update(deleteMembershipSql, id);

            log.info("解散球队完成: teamId={}, captainId={}, 更新球队记录={}, 删除成员记录={}",
                    id, captainId, teamResult, membershipResult);

            return teamResult + membershipResult;
        } catch (Exception e) {
            log.error("解散球队失败: teamId={}, captainId={}, error={}", id, captainId, e.getMessage(), e);
            throw new RuntimeException("解散球队失败: " + e.getMessage());
        }
    }

    /**
     * 检查球队名称是否唯一
     *
     * @param team 球队信息
     * @return 结果
     */
    @Override
    public boolean checkTeamNameUnique(Team team) {
        Long teamId = team.getId() == null ? -1L : team.getId();
        Team info = new Team();
        info.setName(team.getName());
        int count = teamMapper.checkTeamNameUnique(team.getName(), teamId);
        return count == 0;
    }
}