package com.aimockinterview.api.interviews;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateInterviewRequest(
        @NotBlank @Size(max = 80) String role
) {
}
