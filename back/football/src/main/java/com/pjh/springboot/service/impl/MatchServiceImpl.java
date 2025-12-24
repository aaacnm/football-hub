package com.pjh.springboot.service.impl;

import com.pjh.springboot.entity.Match;
import com.pjh.springboot.mapper.MatchMapper;
import com.pjh.springboot.mapper.RegistrationMapper;
import com.pjh.springboot.service.MatchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Match service implementation.
 * @author football
 */
@Service
public class MatchServiceImpl implements MatchService {

    @Autowired
    private MatchMapper matchMapper;

    @Autowired
    private RegistrationMapper registrationMapper;

    @Override
    public boolean createMatch(Match match) {
        if (match == null) {
            return false;
        }

        // Set create/update timestamps.
        LocalDateTime now = LocalDateTime.now();
        match.setCreateTime(now);
        match.setUpdateTime(now);

        // Set default status.
        if (match.getStatus() == null) {
            match.setStatus(0);
        }

        // Set default registered team count.
        if (match.getCurrentTeams() == null) {
            match.setCurrentTeams(0);
        }

        return matchMapper.insert(match) > 0;
    }

    @Override
    public Match getMatchById(Long id) {
        if (id == null) {
            return null;
        }
        return matchMapper.findById(id);
    }

    @Override
    public boolean updateMatch(Match match) {
        if (match == null || match.getId() == null) {
            return false;
        }

        // Set update timestamp.
        match.setUpdateTime(LocalDateTime.now());

        return matchMapper.update(match) > 0;
    }

    @Override
    public boolean cancelMatch(Long id) {
        if (id == null) {
            return false;
        }

        Match match = matchMapper.findById(id);
        if (match == null) {
            return false;
        }

        // Mark match as canceled.
        match.setStatus(4);
        match.setUpdateTime(LocalDateTime.now());

        boolean updated = matchMapper.update(match) > 0;
        if (updated) {
            registrationMapper.updateStatusByMatchId(id, 3, " | match canceled");
        }
        return updated;
    }

    @Override
    public List<Match> getAllMatches() {
        return matchMapper.findAll();
    }

    @Override
    public List<Match> getMatchesByStatus(Integer status) {
        if (status == null) {
            return matchMapper.findAll();
        }
        return matchMapper.findByStatus(status);
    }

    @Override
    public List<Match> getMyOrganizedMatches(Long organizerId) {
        if (organizerId == null) {
            return null;
        }
        return matchMapper.findByOrganizerId(organizerId);
    }
}