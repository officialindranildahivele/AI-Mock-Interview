package com.aimockinterview.api.interviews;

import java.time.Instant;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class InterviewSessionService {
    private static final int MAX_PAGE_SIZE = 100;

    private final InterviewSessionRepository sessions;

    public InterviewSessionService(InterviewSessionRepository sessions) {
        this.sessions = sessions;
    }

    public InterviewSession create(String role) {
        InterviewSession session = new InterviewSession(
                UUID.randomUUID(),
                role.trim(),
                "CREATED",
                Instant.now()
        );
        return sessions.save(session);
    }

    public Page<InterviewSession> findAll(Pageable pageable) {
        Pageable boundedPageable = PageRequest.of(
                pageable.getPageNumber(),
                Math.min(pageable.getPageSize(), MAX_PAGE_SIZE),
                pageable.getSort()
        );
        return sessions.findAll(boundedPageable);
    }

    public InterviewSession findById(UUID id) {
        return sessions.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Interview session not found"
                ));
    }

    public InterviewSession update(UUID id, String role, String status) {
        InterviewSession session = findById(id);
        session.update(role.trim(), status.trim());
        return sessions.save(session);
    }

    public void delete(UUID id) {
        InterviewSession session = findById(id);
        sessions.delete(session);
    }
}
