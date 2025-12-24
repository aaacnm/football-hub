package com.pjh.springboot.service;

import com.pjh.springboot.entity.Match;

import java.util.List;

/**
 * 比赛服务接口
 * @author football
 */
public interface MatchService {

    /**
     * 创建比赛
     */
    boolean createMatch(Match match);

    /**
     * 根据ID获取比赛
     */
    Match getMatchById(Long id);

    /**
     * 更新比赛信息
     */
    boolean updateMatch(Match match);

    /**
     * 取消比赛
     */
    boolean cancelMatch(Long id);

    /**
     * 获取比赛列表
     */
    List<Match> getAllMatches();

    /**
     * 根据状态获取比赛列表
     */
    List<Match> getMatchesByStatus(Integer status);

    /**
     * 获取我组织的比赛
     */
    List<Match> getMyOrganizedMatches(Long organizerId);
}