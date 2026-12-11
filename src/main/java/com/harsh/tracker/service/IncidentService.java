package com.harsh.tracker.service;

import com.harsh.tracker.dto.*;
import com.harsh.tracker.exception.*;
import com.harsh.tracker.model.*;
import com.harsh.tracker.repository.IncidentRepository;
import com.harsh.tracker.security.AppUser;
import java.util.*;
import org.springframework.security.access.AccessDeniedException;
import org.slf4j.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class IncidentService {
    private static final Logger log = LoggerFactory.getLogger(IncidentService.class);
    private static final Map<Status, Set<Status>> ALLOWED = new EnumMap<>(Map.of(
        Status.OPEN, Set.of(Status.IN_PROGRESS),
        Status.IN_PROGRESS, Set.of(Status.OPEN, Status.CLOSED),
        Status.CLOSED, Set.of(Status.OPEN)));
    private final IncidentRepository repo;

    public IncidentService(IncidentRepository repo) { this.repo = repo; }

    public List<Map<String, Object>> search(Status status, Severity severity, String q, int page, int size) {
        if (page < 0 || size < 1 || size > 100)
            throw new BadRequestException("page must be 0 or more and size must be 1 to 100");
        return repo.search(status, severity, q, size, (long) page * size);
    }

    public Map<String, Object> get(int id) {
        return repo.findById(id).orElseThrow(() -> new NotFoundException("No incident " + id));
    }

    @Transactional
    public Map<String, Object> create(NewIncident n, AppUser user) {
        if (!user.isLead())
            n = new NewIncident(n.title(), n.severity(), n.assetId(), user.id());
        int id = repo.insert(n);
        record(id, "Created", user);
        return get(id);
    }

    @Transactional
    public void update(int id, IncidentUpdate u, AppUser user) {
        get(id);
        repo.update(id, u);
        record(id, "Details updated, severity " + u.severity(), user);
    }

    @Transactional
    public void assign(int id, int userId, AppUser user) {
        get(id);
        repo.assign(id, userId);
        record(id, "Assigned to user " + userId, user);
    }

    @Transactional
    public void move(int id, Status next, AppUser user) {
        Status current = repo.lockStatus(id)
            .orElseThrow(() -> new NotFoundException("No incident " + id));
        if (!ALLOWED.get(current).contains(next))
            throw new BadRequestException("Cannot move " + current + " to " + next);
        if (current == Status.CLOSED && !user.isLead())
            throw new AccessDeniedException("Only a lead can reopen");
        repo.updateStatus(id, next);
        record(id, current + " to " + next, user);
    }

    public List<Map<String, Object>> notes(int id) { get(id); return repo.notes(id); }
    public void addNote(int id, NewNote n, AppUser user) { get(id); repo.addNote(id, n, user.id()); }
    public List<Map<String, Object>> history(int id) { get(id); return repo.history(id); }

    private void record(int id, String change, AppUser user) {
        repo.addHistory(id, change, user.id());
        log.info("Incident {}: {} by user {}", id, change, user.id());
    }
}
