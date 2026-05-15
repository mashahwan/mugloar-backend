package com.mugloar.dragontrainer.dto;

import java.util.Objects;

public record Ad(
        String adId,
        String message,
        Integer reward,
        Integer expiresIn,
        Object encrypted,
        String probability
) {
    public Ad {
        Objects.requireNonNull(adId, "adId is required");
        Objects.requireNonNull(message, "message is required");
        Objects.requireNonNull(reward, "reward is required");
        Objects.requireNonNull(expiresIn, "expiresIn is required");
    }

    public boolean isEncrypted() {
        return encrypted != null;
    }
    public boolean hasProbability() {
        return probability != null && !probability.isBlank();
    }
}
