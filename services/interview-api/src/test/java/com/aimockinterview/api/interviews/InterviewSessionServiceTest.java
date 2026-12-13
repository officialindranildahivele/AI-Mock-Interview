package com.aimockinterview.api.interviews;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class InterviewSessionServiceTest {
    @Mock
    private InterviewSessionRepository repository;

    @InjectMocks
    private InterviewSessionService service;

    @Test
    void createsAndPersistsTrimmedSession() {
        when(repository.save(any(InterviewSession.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        InterviewSession session = service.create("  Backend Engineer  ");

        assertEquals("Backend Engineer", session.getRole());
        assertEquals("CREATED", session.getStatus());
        verify(repository).save(session);
    }

    @Test
    void capsRequestedPageSize() {
        when(repository.findAll(any(Pageable.class))).thenReturn(Page.empty());

        service.findAll(PageRequest.of(0, 500));

        ArgumentCaptor<Pageable> pageable = ArgumentCaptor.forClass(Pageable.class);
        verify(repository).findAll(pageable.capture());
        assertEquals(100, pageable.getValue().getPageSize());
    }

    @Test
    void updatesAndDeletesPersistedSession() {
        UUID id = UUID.randomUUID();
        InterviewSession session = new InterviewSession(id, "Backend Engineer", "CREATED", Instant.now());
        when(repository.findById(id)).thenReturn(Optional.of(session));
        when(repository.save(session)).thenReturn(session);

        InterviewSession updated = service.update(id, "  Platform Engineer ", " IN_PROGRESS ");

        assertEquals("Platform Engineer", updated.getRole());
        assertEquals("IN_PROGRESS", updated.getStatus());
        service.delete(id);

        verify(repository).delete(session);
    }

    @Test
    void rejectsUpdateForUnknownSession() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.update(id, "Backend Engineer", "IN_PROGRESS")
        );

        assertEquals(404, exception.getStatusCode().value());
    }
}
