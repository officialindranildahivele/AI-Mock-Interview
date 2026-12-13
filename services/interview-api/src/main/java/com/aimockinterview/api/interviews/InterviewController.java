package com.aimockinterview.api.interviews;

import java.net.URI;
import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/interviews")
public class InterviewController {
    private final InterviewSessionService sessions;

    public InterviewController(InterviewSessionService sessions) {
        this.sessions = sessions;
    }

    @GetMapping
    public List<InterviewSession> listInterviews() {
        return sessions.findAll();
    }

    @PostMapping
    public ResponseEntity<InterviewSession> createInterview(
            @Valid @RequestBody CreateInterviewRequest request
    ) {
        InterviewSession session = sessions.create(request.role());
        URI location = URI.create("/api/v1/interviews/" + session.id());
        return ResponseEntity.created(location).body(session);
    }

    @GetMapping("/{id}")
    public InterviewSession getInterview(@PathVariable UUID id) {
        return sessions.findById(id);
    }
}
