package com.pjh.springboot.controller;

import com.pjh.springboot.common.Result;
import com.pjh.springboot.config.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
public class AdminUserController {

    private final JdbcTemplate jdbcTemplate;
    private final JwtUtil jwtUtil;

    @GetMapping
    public Result<List<Map<String, Object>>> listUsers(@RequestHeader("Authorization") String token) {
        if (!isAdmin(token)) {
            return Result.error("Access denied.");
        }

        String sql = """
            SELECT u.id,
                   u.username,
                   u.nickname,
                   u.mobile,
                   u.avatar,
                   u.role,
                   u.status,
                   u.create_time,
                   GROUP_CONCAT(DISTINCT ut.team_name ORDER BY ut.team_name SEPARATOR ',') AS team_names
            FROM f_sys_user u
            LEFT JOIN (
                SELECT captain_id AS user_id, name AS team_name
                FROM f_team
                WHERE status = 1
                UNION ALL
                SELECT tm.user_id, t.name
                FROM f_team_membership tm
                JOIN f_team t ON t.id = tm.team_id
                WHERE tm.status = 1 AND t.status = 1
            ) ut ON ut.user_id = u.id
            WHERE u.role <> 1
            GROUP BY u.id
            ORDER BY u.create_time DESC
            """;

        List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql);
        List<Map<String, Object>> result = rows.stream().map(this::mapTeams).collect(Collectors.toList());
        return Result.success(result);
    }

    @PutMapping("/{id}/disable")
    public Result<String> disableUser(@PathVariable Long id, @RequestHeader("Authorization") String token) {
        Long operatorId = getUserId(token);
        if (operatorId == null || !isAdmin(token)) {
            return Result.error("Access denied.");
        }
        if (id == null) {
            return Result.error("User id is required.");
        }
        if (id.equals(operatorId)) {
            return Result.error("You cannot disable your own account.");
        }

        Integer role = jdbcTemplate.queryForObject(
            "SELECT role FROM f_sys_user WHERE id = ?",
            Integer.class,
            id
        );
        if (role != null && role == 1) {
            return Result.error("Admin accounts cannot be disabled.");
        }

        int updated = jdbcTemplate.update(
            "UPDATE f_sys_user SET status = 0, update_time = NOW() WHERE id = ?",
            id
        );
        if (updated > 0) {
            return Result.success("User disabled.");
        }
        return Result.error("User not found.");
    }

    @PutMapping("/{id}/enable")
    public Result<String> enableUser(@PathVariable Long id, @RequestHeader("Authorization") String token) {
        Long operatorId = getUserId(token);
        if (operatorId == null || !isAdmin(token)) {
            return Result.error("Access denied.");
        }
        if (id == null) {
            return Result.error("User id is required.");
        }

        Integer role = jdbcTemplate.queryForObject(
            "SELECT role FROM f_sys_user WHERE id = ?",
            Integer.class,
            id
        );
        if (role != null && role == 1) {
            return Result.error("Admin accounts cannot be enabled here.");
        }

        int updated = jdbcTemplate.update(
            "UPDATE f_sys_user SET status = 1, update_time = NOW() WHERE id = ?",
            id
        );
        if (updated > 0) {
            return Result.success("User enabled.");
        }
        return Result.error("User not found.");
    }

    private boolean isAdmin(String token) {
        Long userId = getUserId(token);
        if (userId == null) {
            return false;
        }
        Integer role = jwtUtil.getRoleFromToken(stripBearer(token));
        return role != null && role == 1;
    }

    private Long getUserId(String token) {
        return jwtUtil.getUserIdFromToken(stripBearer(token));
    }

    private String stripBearer(String token) {
        if (token != null && token.startsWith("Bearer ")) {
            return token.substring(7);
        }
        return token;
    }

    private Map<String, Object> mapTeams(Map<String, Object> row) {
        Object teamNames = row.get("team_names");
        List<String> teams;
        if (teamNames == null || teamNames.toString().isBlank()) {
            teams = Collections.emptyList();
        } else {
            teams = Arrays.stream(teamNames.toString().split(","))
                .map(String::trim)
                .filter(value -> !value.isEmpty())
                .collect(Collectors.toList());
        }
        Map<String, Object> mapped = new HashMap<>(row);
        mapped.remove("team_names");
        mapped.put("teams", teams);
        return mapped;
    }
}
