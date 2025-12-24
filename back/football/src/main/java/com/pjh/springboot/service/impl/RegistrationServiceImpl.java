package com.pjh.springboot.service.impl;

import com.pjh.springboot.entity.Registration;
import com.pjh.springboot.entity.Match;
import com.pjh.springboot.mapper.MatchMapper;
import com.pjh.springboot.mapper.RegistrationMapper;
import com.pjh.springboot.service.RegistrationService;
import com.pjh.springboot.vo.RegistrationDetailVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 鎶ュ悕鏈嶅姟瀹炵幇绫? * @author football
 */
@Service
public class RegistrationServiceImpl implements RegistrationService {

    @Autowired
    private RegistrationMapper registrationMapper;

    @Autowired
    private MatchMapper matchMapper;

    @Override
    public boolean createRegistration(Registration registration) {
        if (registration == null) {
            return false;
        }
        if (registration.getMatchId() == null || registration.getTeamId() == null) {
            return false;
        }

        // 妫€鏌ユ槸鍚﹀凡鎶ュ悕
        Match match = matchMapper.findById(registration.getMatchId());
        if (match == null || match.getStatus() == null || match.getStatus() != 0) {
            return false;
        }
        LocalDateTime now = LocalDateTime.now();
        if (match.getMatchTime() != null) {
            LocalDateTime cutoff = match.getMatchTime().minusDays(7);
            if (now.isAfter(match.getMatchTime()) || !now.isBefore(cutoff)) {
                return false;
            }
        }
        if (match.getRegistrationStartTime() != null && now.isBefore(match.getRegistrationStartTime())) {
            return false;
        }
        if (match.getRegistrationEndTime() != null && now.isAfter(match.getRegistrationEndTime())) {
            return false;
        }
        if (match.getMaxTeams() != null && match.getCurrentTeams() != null
            && match.getCurrentTeams() >= match.getMaxTeams()) {
            return false;
        }

        Registration existing = registrationMapper.findByMatchIdAndTeamIdAll(
            registration.getMatchId(),
            registration.getTeamId()
        );
        if (existing != null) {
            if (existing.getStatus() != null && (existing.getStatus() == 2 || existing.getStatus() == 3)) {
                LocalDateTime reopenTime = LocalDateTime.now();
                return registrationMapper.reopenCanceledRegistration(existing.getId(), reopenTime, reopenTime) > 0;
            }
            return false;
        }

        // 璁剧疆鍒涘缓鏃堕棿鍜屾洿鏂版椂闂?
        registration.setCreateTime(now);
        registration.setUpdateTime(now);
        registration.setApplyTime(now);

        // 璁剧疆鍒濆鐘舵€?
        if (registration.getStatus() == null) {
            registration.setStatus(0); // 寰呭鏍?
        }

        return registrationMapper.insert(registration) > 0;
    }

    @Override
    public Registration getRegistrationById(Long id) {
        if (id == null) {
            return null;
        }
        return registrationMapper.findById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateRegistrationStatus(Long id, Integer status, Long auditorId, String remark) {
        if (id == null || status == null) {
            return false;
        }

        Registration registration = registrationMapper.findById(id);
        if (registration == null) {
            return false;
        }
        if (registration.getStatus() != null && registration.getStatus() != 0) {
            return false;
        }

        registration.setStatus(status);
        registration.setAuditorId(auditorId);
        if (remark != null && !remark.trim().isEmpty()) {
            registration.setRemark(remark.trim());
        }
        registration.setAuditTime(LocalDateTime.now());
        registration.setUpdateTime(LocalDateTime.now());

        boolean updated = registrationMapper.update(registration) > 0;
        if (!updated) {
            return false;
        }

        if (status == 1) {
            Match match = matchMapper.findById(registration.getMatchId());
            if (match == null || match.getStatus() == null || (match.getStatus() != 0 && match.getStatus() != 1)) {
                throw new IllegalStateException("Match is not open for approval.");
            }
            if (match.getMatchTime() != null) {
                LocalDateTime now = LocalDateTime.now();
                if (now.isAfter(match.getMatchTime())) {
                    throw new IllegalStateException("Match time has passed.");
                }
                if (!now.isBefore(match.getMatchTime().minusDays(7))) {
                    throw new IllegalStateException("Match registration is closed.");
                }
            }
            int changed = matchMapper.incrementCurrentTeamsIfAvailable(registration.getMatchId());
            if (changed == 0) {
                throw new IllegalStateException("Match is full.");
            }
        }

        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelRegistration(Long id) {
        if (id == null) {
            return false;
        }

        Registration registration = registrationMapper.findById(id);
        if (registration == null) {
            return false;
        }
        Integer previousStatus = registration.getStatus();
        if (previousStatus != null && previousStatus == 3) {
            return false;
        }

        // 璁剧疆鐘舵€佷负宸插彇娑?
        registration.setStatus(3);
        registration.setUpdateTime(LocalDateTime.now());

        boolean updated = registrationMapper.update(registration) > 0;
        if (!updated) {
            return false;
        }

        if (previousStatus != null && previousStatus == 1) {
            matchMapper.decrementCurrentTeams(registration.getMatchId());
        }

        return true;
    }

    @Override
    public List<Registration> getRegistrationsByMatchId(Long matchId) {
        if (matchId == null) {
            return null;
        }
        return registrationMapper.findByMatchId(matchId);
    }

    @Override
    public List<Registration> getRegistrationsByTeamId(Long teamId) {
        if (teamId == null) {
            return null;
        }
        return registrationMapper.findByTeamId(teamId);
    }

    @Override
    public boolean hasRegistered(Long matchId, Long teamId) {
        if (matchId == null || teamId == null) {
            return false;
        }
        return registrationMapper.findByMatchIdAndTeamId(matchId, teamId) != null;
    }

    @Override
    public List<RegistrationDetailVO> getAdminRegistrations(Integer status,
                                                            String matchTitle,
                                                            String teamName,
                                                            String startTime,
                                                            String endTime) {
        return registrationMapper.findAdminDetails(status, matchTitle, teamName, startTime, endTime);
    }

    @Override
    public List<RegistrationDetailVO> getMyRegistrations(Long userId,
                                                         Integer status,
                                                         String matchTitle,
                                                         String startTime,
                                                         String endTime) {
        if (userId == null) {
            return List.of();
        }
        return registrationMapper.findMyDetails(userId, status, matchTitle, startTime, endTime);
    }
}


