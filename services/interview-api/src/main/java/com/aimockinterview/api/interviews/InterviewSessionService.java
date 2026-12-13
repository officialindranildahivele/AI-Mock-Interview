package com.aimockinterview.api.interviews;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class InterviewSessionService {
    private final ConcurrentMap<UUID, InterviewSession> sessions = new ConcurrentHashMap<>();

    public InterviewSession create(String role) {
        InterviewSession session = new InterviewSession(
                UUID.randomUUID(),
                role.trim(),
                "CREATED",
                Instant.now()
        );
        sessions.put(session.id(), session);
        return session;
    }

    public List<InterviewSession> findAll() {
        return sessions.values().stream()
                .sorted(Comparator.comparing(InterviewSession::createdAt).reversed())
                .toList();
    }

    public InterviewSession findById(UUID id) {
        InterviewSession session = sessions.get(id);
        if (session == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Interview session not found");
        }
        return session;
    }
}
