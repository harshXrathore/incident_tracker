package com.harsh.tracker.controller;

import com.harsh.tracker.dto.*;
import com.harsh.tracker.model.*;
import com.harsh.tracker.service.IncidentService;
import com.harsh.tracker.security.AppUser;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/incidents")
public class IncidentController {
    private final IncidentService service;

    public IncidentController(IncidentService service) { this.service = service; }

    @GetMapping
    List<Map<String, Object>> search(@RequestParam(required = false) Status status,
            @RequestParam(required = false) Severity severity, @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return service.search(status, severity, q, page, size);
    }

    @GetMapping("/{id}") Map<String, Object> get(@PathVariable int id) { return service.get(id); }

    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    Map<String, Object> create(@Valid @RequestBody NewIncident n, @AuthenticationPrincipal AppUser user) {
        return service.create(n, user);
    }

    @PutMapping("/{id}")
    void update(@PathVariable int id, @Valid @RequestBody IncidentUpdate u, @AuthenticationPrincipal AppUser user) {
        service.update(id, u, user);
    }

    @PutMapping("/{id}/assignee/{userId}")
    void assign(@PathVariable int id, @PathVariable int userId, @AuthenticationPrincipal AppUser user) {
        service.assign(id, userId, user);
    }

    @PutMapping("/{id}/status/{next}")
    void move(@PathVariable int id, @PathVariable Status next, @AuthenticationPrincipal AppUser user) {
        service.move(id, next, user);
    }

    @GetMapping("/{id}/history") List<Map<String, Object>> history(@PathVariable int id) { return service.history(id); }
    @GetMapping("/{id}/notes") List<Map<String, Object>> notes(@PathVariable int id) { return service.notes(id); }

    @PostMapping("/{id}/notes") @ResponseStatus(HttpStatus.CREATED)
    void addNote(@PathVariable int id, @Valid @RequestBody NewNote n, @AuthenticationPrincipal AppUser user) {
        service.addNote(id, n, user);
    }
}
