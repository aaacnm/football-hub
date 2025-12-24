package com.pjh.springboot.controller;

import com.pjh.springboot.common.Result;
import com.pjh.springboot.config.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final JdbcTemplate jdbcTemplate;
    private final JwtUtil jwtUtil;

    @GetMapping("/user")
    public Result<Map<String, Object>> getUserNotifications(@RequestHeader("Authorization") String token) {
        Long userId = getUserId(token);
        if (userId == null) {
            return Result.error("Invalid token.");
        }

        Map<String, Object> data = new HashMap<>();
        List<Long> teamIds = getUserTeamIds(userId);

        if (teamIds.isEmpty()) {
            data.put("registrations", List.of());
            data.put("upcomingMatches", List.of());
            data.put("registrationCount", 0);
            data.put("upcomingCount", 0);
            return Result.success(data);
        }

        String inClause = teamIds.stream().map(id -> "?").collect(Collectors.joining(","));
        List<Object> params = new ArrayList<>(teamIds);

        String regSql = """
            SELECT r.id,
                   r.status,
                   r.apply_time,
                   r.audit_time,
                   r.remark,
                   t.name AS team_name,
                   m.id AS match_id,
                   m.title AS match_title,
                   m.match_time,
                   m.location
            FROM f_registration r
            JOIN f_team t ON r.team_id = t.id
            JOIN f_match m ON r.match_id = m.id
            WHERE r.team_id IN (%s)
            ORDER BY r.apply_time DESC
            LIMIT 50
            """.formatted(inClause);
        List<Map<String, Object>> registrations = jdbcTemplate.queryForList(regSql, params.toArray());

        String upcomingSql = """
            SELECT DISTINCT m.id AS match_id,
                            m.title AS match_title,
                            m.match_time,
                            m.location
            FROM f_registration r
            JOIN f_match m ON r.match_id = m.id
            WHERE r.team_id IN (%s)
              AND r.status = 1
              AND m.match_time >= NOW()
              AND m.match_time <= DATE_ADD(NOW(), INTERVAL 7 DAY)
            ORDER BY m.match_time ASC
            LIMIT 20
            """.formatted(inClause);
        List<Map<String, Object>> upcomingMatches = jdbcTemplate.queryForList(upcomingSql, params.toArray());

        data.put("registrations", registrations);
        data.put("upcomingMatches", upcomingMatches);
        data.put("registrationCount", registrations.size());
        data.put("upcomingCount", upcomingMatches.size());
        return Result.success(data);
    }

    @GetMapping("/admin")
    public Result<Map<String, Object>> getAdminNotifications(@RequestHeader("Authorization") String token) {
        Long userId = getUserId(token);
        if (userId == null) {
            return Result.error("Invalid token.");
        }

        Map<String, Object> data = new HashMap<>();

        String pendingMatchSql = """
            SELECT r.id,
                   r.apply_time,
                   t.name AS team_name,
                   m.title AS match_title
            FROM f_registration r
            JOIN f_team t ON r.team_id = t.id
            JOIN f_match m ON r.match_id = m.id
            WHERE r.status = 0
            ORDER BY r.apply_time DESC
            LIMIT 50
            """;
        List<Map<String, Object>> pendingMatch = jdbcTemplate.queryForList(pendingMatchSql);

        String pendingTeamSql = """
            SELECT t.id,
                   t.name,
                   t.create_time,
                   u.username AS captain_username,
                   u.nickname AS captain_nickname
            FROM f_team t
            JOIN f_sys_user u ON t.captain_id = u.id
            WHERE t.review_status = 0
            ORDER BY t.create_time DESC
            LIMIT 50
            """;
        List<Map<String, Object>> pendingTeams = jdbcTemplate.queryForList(pendingTeamSql);

        String pendingAdminSql = """
            SELECT a.id,
                   a.apply_time,
                   a.reason,
                   u.username,
                   u.nickname
            FROM f_admin_application a
            JOIN f_sys_user u ON a.user_id = u.id
            WHERE a.status = 0
            ORDER BY a.apply_time DESC
            LIMIT 50
            """;
        List<Map<String, Object>> pendingAdmins = jdbcTemplate.queryForList(pendingAdminSql);

        Integer matchCount = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM f_registration WHERE status = 0",
            Integer.class
        );
        Integer teamCount = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM f_team WHERE review_status = 0",
            Integer.class
        );
        Integer adminCount = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM f_admin_application WHERE status = 0",
            Integer.class
        );

        data.put("pendingMatchRegistrations", pendingMatch);
        data.put("pendingTeamApplications", pendingTeams);
        data.put("pendingAdminApplications", pendingAdmins);
        data.put("pendingMatchCount", matchCount != null ? matchCount : 0);
        data.put("pendingTeamCount", teamCount != null ? teamCount : 0);
        data.put("pendingAdminCount", adminCount != null ? adminCount : 0);
        return Result.success(data);
    }

    private Long getUserId(String token) {
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        return jwtUtil.getUserIdFromToken(token);
    }

    private List<Long> getUserTeamIds(Long userId) {
        String sql = """
            SELECT id FROM f_team WHERE captain_id = ? AND status = 1
            UNION
            SELECT team_id FROM f_team_membership WHERE user_id = ? AND status = 1
            """;
        return jdbcTemplate.queryForList(sql, Long.class, userId, userId);
    }
}
