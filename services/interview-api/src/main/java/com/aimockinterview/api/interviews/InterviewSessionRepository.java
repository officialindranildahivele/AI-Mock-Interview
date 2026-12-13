package com.aimockinterview.api.interviews;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface InterviewSessionRepository extends JpaRepository<InterviewSession, UUID> {
}
