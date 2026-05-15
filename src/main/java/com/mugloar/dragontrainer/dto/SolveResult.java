package com.mugloar.dragontrainer.dto;

import java.util.Objects;

public record SolveResult(
        Boolean success,
        Integer lives,
        Integer gold,
        Integer score,
        Integer highScore,
        Integer turn,
        String message
) {
    public SolveResult {
        Objects.requireNonNull(success, "success is required");
        Objects.requireNonNull(lives, "lives is required");
        Objects.requireNonNull(gold, "gold is required");
        Objects.requireNonNull(score, "score is required");
        Objects.requireNonNull(highScore, "highScore is required");
        Objects.requireNonNull(turn, "turn is required");
        Objects.requireNonNull(message, "message is required");
    }
}
