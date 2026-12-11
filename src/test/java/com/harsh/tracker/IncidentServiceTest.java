package com.harsh.tracker;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.harsh.tracker.exception.BadRequestException;
import com.harsh.tracker.model.Status;
import com.harsh.tracker.repository.IncidentRepository;
import com.harsh.tracker.security.AppUser;
import com.harsh.tracker.service.IncidentService;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;

class IncidentServiceTest {
    private final IncidentRepository repo = mock(IncidentRepository.class);
    private final IncidentService service = new IncidentService(repo);
    private final AppUser analyst = new AppUser(1, "Asha", "x", "ANALYST");
    private final AppUser lead = new AppUser(3, "Meera", "x", "LEAD");

    private void current(Status status) {
        when(repo.lockStatus(1)).thenReturn(Optional.of(status));
    }

    @Test
    void cannotCloseAnIncidentThatWasNotStarted() {
        current(Status.OPEN);
        assertThrows(BadRequestException.class, () -> service.move(1, Status.CLOSED, lead));
        verify(repo, never()).updateStatus(anyInt(), any());
    }

    @Test
    void analystCannotReopen() {
        current(Status.CLOSED);
        assertThrows(AccessDeniedException.class, () -> service.move(1, Status.OPEN, analyst));
        verify(repo, never()).updateStatus(anyInt(), any());
    }

    @Test
    void leadCanReopen() {
        current(Status.CLOSED);
        service.move(1, Status.OPEN, lead);
        verify(repo).updateStatus(1, Status.OPEN);
        verify(repo).addHistory(1, "CLOSED to OPEN", 3);
    }
}
