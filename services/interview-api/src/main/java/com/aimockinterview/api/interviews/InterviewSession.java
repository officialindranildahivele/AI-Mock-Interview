package com.aimockinterview.api.interviews;

import java.time.Instant;
import java.util.UUID;

public record InterviewSession(
        UUID id,
        String role,
        String status,
        Instant createdAt
) {
}
