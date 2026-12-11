package com.harsh.tracker.repository;

import com.harsh.tracker.dto.*;
import com.harsh.tracker.model.*;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class IncidentRepository {
    private static final String SELECT = """
        SELECT i.id, i.title, i.severity, i.status, i.created_at, a.hostname, u.name AS analyst
        FROM incidents i
        JOIN assets a ON a.id = i.asset_id
        JOIN users u ON u.id = i.assigned_to
        """;
    private final JdbcTemplate db;

    public IncidentRepository(JdbcTemplate db) { this.db = db; }

    public List<Map<String, Object>> search(Status status, Severity severity, String q, int size, long offset) {
        StringBuilder sql = new StringBuilder(SELECT).append("WHERE 1 = 1");
        List<Object> args = new ArrayList<>();
        if (status != null) { sql.append(" AND i.status = ?"); args.add(status.name()); }
        if (severity != null) { sql.append(" AND i.severity = ?"); args.add(severity.name()); }
        if (q != null && !q.isBlank()) { sql.append(" AND i.title ILIKE ?"); args.add("%" + q.strip() + "%"); }
        sql.append(" ORDER BY i.created_at DESC, i.id DESC LIMIT ? OFFSET ?");
        args.add(size);
        args.add(offset);
        return db.queryForList(sql.toString(), args.toArray());
    }

    public Optional<Map<String, Object>> findById(int id) {
        return db.queryForList(SELECT + "WHERE i.id = ?", id).stream().findFirst();
    }

    public Optional<Status> lockStatus(int id) {
        return db.queryForList("SELECT status FROM incidents WHERE id = ? FOR UPDATE", String.class, id)
            .stream().findFirst().map(Status::valueOf);
    }

    public int insert(NewIncident n) {
        return db.queryForObject(
            "INSERT INTO incidents (title, severity, asset_id, assigned_to) VALUES (?, ?, ?, ?) RETURNING id",
            Integer.class, n.title().strip(), n.severity().name(), n.assetId(), n.assignedTo());
    }

    public void update(int id, IncidentUpdate u) {
        db.update("UPDATE incidents SET title = ?, severity = ? WHERE id = ?",
            u.title().strip(), u.severity().name(), id);
    }

    public void assign(int id, int userId) {
        db.update("UPDATE incidents SET assigned_to = ? WHERE id = ?", userId, id);
    }

    public void updateStatus(int id, Status s) {
        db.update("""
            UPDATE incidents SET status = ?,
              closed_at = CASE WHEN ? = 'CLOSED' THEN now() ELSE NULL END
            WHERE id = ?""", s.name(), s.name(), id);
    }

    public void addHistory(int id, String change, int userId) {
        db.update("INSERT INTO incident_history (incident_id, change, changed_by) VALUES (?, ?, ?)", id, change, userId);
    }

    public List<Map<String, Object>> history(int id) {
        return db.queryForList(
            "SELECT h.change, h.created_at, u.name AS changed_by FROM incident_history h "
            + "LEFT JOIN users u ON u.id = h.changed_by WHERE h.incident_id = ? ORDER BY h.id", id);
    }

    public List<Map<String, Object>> notes(int id) {
        return db.queryForList("""
            SELECT u.name, n.note, n.created_at FROM incident_notes n
            JOIN users u ON u.id = n.user_id
            WHERE n.incident_id = ? ORDER BY n.id""", id);
    }

    public void addNote(int id, NewNote n, int userId) {
        db.update("INSERT INTO incident_notes (incident_id, user_id, note) VALUES (?, ?, ?)",
            id, userId, n.note().strip());
    }
}
