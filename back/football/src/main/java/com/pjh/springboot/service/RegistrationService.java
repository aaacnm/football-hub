package com.pjh.springboot.service;

import com.pjh.springboot.entity.Registration;
import com.pjh.springboot.vo.RegistrationDetailVO;

import java.util.List;

/**
 * 报名服务接口
 * @author football
 */
public interface RegistrationService {

    /**
     * 创建报名
     */
    boolean createRegistration(Registration registration);

    /**
     * 根据ID获取报名
     */
    Registration getRegistrationById(Long id);

    /**
     * 更新报名状态
     */
    boolean updateRegistrationStatus(Long id, Integer status, Long auditorId, String remark);

    /**
     * 取消报名
     */
    boolean cancelRegistration(Long id);

    /**
     * 根据比赛ID获取报名列表
     */
    List<Registration> getRegistrationsByMatchId(Long matchId);

    /**
     * 根据球队ID获取报名列表
     */
    List<Registration> getRegistrationsByTeamId(Long teamId);

    /**
     * 检查是否已报名
     */
    boolean hasRegistered(Long matchId, Long teamId);

    List<RegistrationDetailVO> getAdminRegistrations(Integer status,
                                                     String matchTitle,
                                                     String teamName,
                                                     String startTime,
                                                     String endTime);

    List<RegistrationDetailVO> getMyRegistrations(Long userId,
                                                  Integer status,
                                                  String matchTitle,
                                                  String startTime,
                                                  String endTime);
}
