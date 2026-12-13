package com.aimockinterview.api.interviews;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateInterviewRequest(
        @NotBlank @Size(max = 80) String role,
        @NotBlank @Size(max = 40) String status
) {
}
