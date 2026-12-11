package com.harsh.tracker;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.harsh.tracker.dto.NewIncident;
import com.harsh.tracker.model.*;
import com.harsh.tracker.security.AppUser;
import com.harsh.tracker.service.IncidentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

@SpringBootTest
class IncidentDatabaseTest {
    @Autowired IncidentService service;
    @Autowired JdbcTemplate db;
    private final AppUser analyst = new AppUser(1, "Asha", "x", "ANALYST");

    @BeforeEach
    void clean() {
        // Stop if this is not the test database, because the next line deletes data
        assertEquals("tracker_test", db.queryForObject("SELECT current_database()", String.class));
        db.execute("TRUNCATE incidents RESTART IDENTITY CASCADE");
    }

    @Test
    void analystIncidentsAreSelfAssigned() {
        var saved = service.create(new NewIncident("Phishing mail", Severity.HIGH, 1, 2), analyst);
        assertEquals("Asha", saved.get("analyst"));
    }

    @Test
    void searchFiltersBySeverityAndTitle() {
        service.create(new NewIncident("Phishing mail", Severity.HIGH, 1, 1), analyst);
        service.create(new NewIncident("Lost laptop", Severity.LOW, 3, 1), analyst);
        assertEquals(1, service.search(null, Severity.HIGH, "phish", 0, 10).size());
    }

    @Test
    void closingRecordsTimeAndHistory() {
        int id = (Integer) service.create(new NewIncident("Port scan", Severity.LOW, 1, 1), analyst).get("id");
        service.move(id, Status.IN_PROGRESS, analyst);
        service.move(id, Status.CLOSED, analyst);
        assertEquals(3, service.history(id).size());
        assertEquals(1, db.queryForObject(
            "SELECT COUNT(*) FROM incidents WHERE closed_at IS NOT NULL", Integer.class));
    }
}
