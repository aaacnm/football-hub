package com.pjh.springboot.controller;

import com.pjh.springboot.common.Result;
import com.pjh.springboot.config.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 缁熻鏁版嵁鎺у埗鍣? * @author football
 */
@RestController
@RequestMapping("/api/statistics")
@RequiredArgsConstructor
public class StatisticsController {

    private final JdbcTemplate jdbcTemplate;
    private final JwtUtil jwtUtil;

    /**
     * 鑾峰彇绠＄悊鍛樹富椤电粺璁℃暟鎹?     */
    @GetMapping("/admin-dashboard")
    public Result<Map<String, Object>> getAdminDashboardStats(@RequestHeader("Authorization") String token) {
        try {
            if (!isAdmin(token)) {
                return Result.error("Access denied.");
            }

            Map<String, Object> stats = new HashMap<>();

            // è?·??–?€??ˉ”èμ???°
            String matchCountSql = "SELECT COUNT(*) FROM f_match";
            Integer totalMatches = jdbcTemplate.queryForObject(matchCountSql, Integer.class);
            stats.put("totalMatches", totalMatches != null ? totalMatches : 0);

            // è?·??–?€????é????°
            String teamCountSql = "SELECT COUNT(*) FROM f_team";
            Integer totalTeams = jdbcTemplate.queryForObject(teamCountSql, Integer.class);
            stats.put("totalTeams", totalTeams != null ? totalTeams : 0);

            // è?·??–??…????‰1?”3èˉ·??°???????€???o0????”3èˉ·??‰
            String pendingSql = "SELECT COUNT(*) FROM f_registration WHERE status = 0";
            Integer pendingApplications = jdbcTemplate.queryForObject(pendingSql, Integer.class);
            stats.put("pendingApplications", pendingApplications != null ? pendingApplications : 0);

            // è?·??–?€??”¨??·??°
            String userCountSql = "SELECT COUNT(*) FROM f_sys_user";
            Integer totalUsers = jdbcTemplate.queryForObject(userCountSql, Integer.class);
            stats.put("totalUsers", totalUsers != null ? totalUsers : 0);

            return Result.success(stats);
        } catch (Exception e) {
            return Result.error("è?·??–???è????°????¤±è′￥: " + e.getMessage());
        }
    }

    /**
     * 鑾峰彇鐞冨憳涓婚〉缁熻鏁版嵁
     */
    @GetMapping("/player-dashboard")
    public Result<Map<String, Object>> getPlayerDashboardStats(@RequestHeader("Authorization") String token) {
        try {
            Long userId = getUserIdFromToken(token);
            if (userId == null) {
                return Result.error("Invalid token.");
            }

            Map<String, Object> stats = new HashMap<>();

            String teamCountSql = """
                SELECT COUNT(DISTINCT team_id) FROM (
                    SELECT id AS team_id FROM f_team WHERE captain_id = ? AND status = 1
                    UNION
                    SELECT team_id FROM f_team_membership WHERE user_id = ? AND status = 1
                ) t
                """;
            Integer myTeams = jdbcTemplate.queryForObject(teamCountSql, Integer.class, userId, userId);
            stats.put("myTeams", myTeams != null ? myTeams : 0);

            String availableMatchesSql = "SELECT COUNT(*) FROM f_match WHERE status = 0";
            Integer availableMatches = jdbcTemplate.queryForObject(availableMatchesSql, Integer.class);
            stats.put("availableMatches", availableMatches != null ? availableMatches : 0);

            String myRegistrationsSql = """
                SELECT COUNT(*) FROM f_registration r
                WHERE r.team_id IN (
                    SELECT id FROM f_team WHERE captain_id = ? AND status = 1
                    UNION
                    SELECT team_id FROM f_team_membership WHERE user_id = ? AND status = 1
                )
                """;
            Integer myApplications = jdbcTemplate.queryForObject(myRegistrationsSql, Integer.class, userId, userId);
            stats.put("myApplications", myApplications != null ? myApplications : 0);

            return Result.success(stats);
        } catch (Exception e) {
            return Result.error("è?·??–???è????°????¤±è′￥: " + e.getMessage());
        }
    }
    private Long getUserIdFromToken(String token) {
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        return jwtUtil.getUserIdFromToken(token);
    }

    private boolean isAdmin(String token) {
        try {
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            Integer role = jwtUtil.getRoleFromToken(token);
            return role != null && role == 1;
        } catch (Exception e) {
            return false;
        }
    }

}
