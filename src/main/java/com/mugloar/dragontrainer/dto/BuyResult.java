package com.mugloar.dragontrainer.dto;

import java.util.Objects;

public record BuyResult(
        Boolean shoppingSuccess,
        Integer gold,
        Integer lives,
        Integer level,
        Integer turn
) {
    public BuyResult {
        Objects.requireNonNull(shoppingSuccess, "shoppingSuccess is required");
        Objects.requireNonNull(gold, "gold is required");
        Objects.requireNonNull(lives, "lives is required");
        Objects.requireNonNull(level, "level is required");
        Objects.requireNonNull(turn, "turn is required");
    }
}
