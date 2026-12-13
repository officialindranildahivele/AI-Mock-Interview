package com.aimockinterview.api.interviews;

import java.net.URI;
import java.util.UUID;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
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
    public Page<InterviewSession> listInterviews(
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC)
            Pageable pageable
    ) {
        return sessions.findAll(pageable);
    }

    @PostMapping
    public ResponseEntity<InterviewSession> createInterview(
            @Valid @RequestBody CreateInterviewRequest request
    ) {
        InterviewSession session = sessions.create(request.role());
        URI location = URI.create("/api/v1/interviews/" + session.getId());
        return ResponseEntity.created(location).body(session);
    }

    @GetMapping("/{id}")
    public InterviewSession getInterview(@PathVariable UUID id) {
        return sessions.findById(id);
    }

    @PutMapping("/{id}")
    public InterviewSession updateInterview(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateInterviewRequest request
    ) {
        return sessions.update(id, request.role(), request.status());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteInterview(@PathVariable UUID id) {
        sessions.delete(id);
        return ResponseEntity.noContent().build();
    }
}
