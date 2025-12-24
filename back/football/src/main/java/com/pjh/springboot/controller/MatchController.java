package com.pjh.springboot.controller;

import com.pjh.springboot.common.Result;
import com.pjh.springboot.config.JwtUtil;
import com.pjh.springboot.entity.Match;
import com.pjh.springboot.service.MatchService;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Match controller.
 */
@RestController
@RequestMapping("/api/matches")
@RequiredArgsConstructor
public class MatchController {

    private final MatchService matchService;
    private final JwtUtil jwtUtil;
    private final JdbcTemplate jdbcTemplate;

    /**
     * Create a match (admin).
     */
    @PostMapping
    public Result<String> createMatch(@RequestBody Match match, @RequestHeader("Authorization") String token) {
        try {
            if (!isAdmin(token)) {
                return Result.error("Access denied.");
            }

            Long organizerId = jwtUtil.getUserIdFromToken(stripBearer(token));
            match.setOrganizerId(organizerId);

            boolean success = matchService.createMatch(match);
            if (success) {
                return Result.success("Match created.");
            }
            return Result.error("Match creation failed.");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * Get match list.
     */
    @GetMapping
    public Result<List<Match>> getMatches(@RequestParam(required = false) Integer status) {
        try {
            List<Match> matches = status != null
                ? matchService.getMatchesByStatus(status)
                : matchService.getAllMatches();
            return Result.success(matches);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * Get match by id.
     */
    @GetMapping("/{id}")
    public Result<Match> getMatch(@PathVariable Long id) {
        try {
            Match match = matchService.getMatchById(id);
            if (match != null) {
                return Result.success(match);
            }
            return Result.error("Match not found.");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * Get registered teams for a match.
     */
    @GetMapping("/{id}/teams")
    public Result<List<Map<String, Object>>> getMatchTeams(@PathVariable Long id,
                                                           @RequestHeader("Authorization") String token) {
        try {
            if (jwtUtil.getUserIdFromToken(stripBearer(token)) == null) {
                return Result.error("Invalid token.");
            }

            String sql = """
                SELECT t.id,
                       t.name,
                       t.logo,
                       t.description
                FROM f_registration r
                JOIN f_team t ON r.team_id = t.id
                WHERE r.match_id = ?
                  AND r.status = 1
                ORDER BY t.name ASC
                """;
            List<Map<String, Object>> teams = jdbcTemplate.queryForList(sql, id);
            return Result.success(teams);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * Update a match (admin).
     */
    @PutMapping("/{id}")
    public Result<String> updateMatch(@PathVariable Long id,
                                      @RequestBody Match match,
                                      @RequestHeader("Authorization") String token) {
        try {
            if (!isAdmin(token)) {
                return Result.error("Access denied.");
            }

            match.setId(id);
            boolean success = matchService.updateMatch(match);
            if (success) {
                return Result.success("Match updated.");
            }
            return Result.error("Match update failed.");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * Cancel a match (admin).
     */
    @DeleteMapping("/{id}")
    public Result<String> cancelMatch(@PathVariable Long id, @RequestHeader("Authorization") String token) {
        try {
            if (!isAdmin(token)) {
                return Result.error("Access denied.");
            }

            boolean success = matchService.cancelMatch(id);
            if (success) {
                return Result.success("Match canceled.");
            }
            return Result.error("Match cancel failed.");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * Get matches organized by current admin.
     */
    @GetMapping("/my-organized")
    public Result<List<Match>> getMyOrganizedMatches(@RequestHeader("Authorization") String token) {
        try {
            if (!isAdmin(token)) {
                return Result.error("Access denied.");
            }

            Long organizerId = jwtUtil.getUserIdFromToken(stripBearer(token));
            List<Match> matches = matchService.getMyOrganizedMatches(organizerId);
            return Result.success(matches);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    private boolean isAdmin(String token) {
        try {
            Integer role = jwtUtil.getRoleFromToken(stripBearer(token));
            return role != null && role == 1;
        } catch (Exception e) {
            return false;
        }
    }

    private String stripBearer(String token) {
        if (token != null && token.startsWith("Bearer ")) {
            return token.substring(7);
        }
        return token;
    }
}
