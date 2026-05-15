package com.mugloar.dragontrainer.dto;

import jakarta.validation.constraints.NotBlank;

public record SolveAdRequest(
        @NotBlank(message = "adId is required")
        String adId
) {
}