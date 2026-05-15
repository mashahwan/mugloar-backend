package com.mugloar.dragontrainer.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record GameRunRequest(
        @Min(value = 1, message = "targetScore must be at least 1")
        Integer targetScore,

        @Min(value = 1, message = "maxSteps must be at least 1")
        @Max(value = 500, message = "maxSteps must not be greater than 500")
        Integer maxSteps
) {
    public int resolvedTargetScore() {
        return targetScore != null ? targetScore : 1000;
    }

    public int resolvedMaxSteps() {
        return maxSteps != null ? maxSteps : 100;
    }
}
