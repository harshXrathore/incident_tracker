package com.harsh.tracker.controller;

import com.harsh.tracker.exception.NotFoundException;
import com.harsh.tracker.security.AppUser;
import java.util.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class LookupController {
    private static final Map<String, String> REPORTS = Map.of(
        "open-per-analyst", """
            SELECT u.name, COUNT(i.id) AS open_count FROM users u
            LEFT JOIN incidents i ON i.assigned_to = u.id AND i.status <> 'CLOSED'
            GROUP BY u.id, u.name ORDER BY open_count DESC""",
        "avg-closure-hours", """
            SELECT severity, ROUND(AVG(EXTRACT(EPOCH FROM closed_at - created_at)) / 3600, 2) AS hours
            FROM incidents WHERE status = 'CLOSED' GROUP BY severity""",
        "repeat-assets", """
            SELECT a.hostname, COUNT(*) AS total FROM assets a
            JOIN incidents i ON i.asset_id = a.id
            GROUP BY a.hostname HAVING COUNT(*) > 1 ORDER BY total DESC""",
        "analyst-rank", """
            SELECT u.name, COUNT(i.id) AS closed, RANK() OVER (ORDER BY COUNT(i.id) DESC) AS position
            FROM users u LEFT JOIN incidents i ON i.assigned_to = u.id AND i.status = 'CLOSED'
            GROUP BY u.id, u.name""",
        "above-average-assets", """
            SELECT asset_id, COUNT(*) AS total FROM incidents GROUP BY asset_id
            HAVING COUNT(*) > (SELECT AVG(c) FROM
              (SELECT COUNT(*) AS c FROM incidents GROUP BY asset_id) t)""");
    private final JdbcTemplate db;

    public LookupController(JdbcTemplate db) { this.db = db; }

    @GetMapping("/me")
    Map<String, Object> me(@AuthenticationPrincipal AppUser user) {
        return Map.of("id", user.id(), "name", user.name(), "lead", user.isLead());
    }

    @GetMapping("/users")
    List<Map<String, Object>> users() { return db.queryForList("SELECT id, name FROM users ORDER BY name"); }

    @GetMapping("/assets")
    List<Map<String, Object>> assets() {
        return db.queryForList("SELECT id, hostname AS name FROM assets ORDER BY hostname");
    }

    @GetMapping("/reports/{name}")
    List<Map<String, Object>> report(@PathVariable String name) {
        String sql = REPORTS.get(name);
        if (sql == null) throw new NotFoundException("Unknown report");
        return db.queryForList(sql);
    }
}
