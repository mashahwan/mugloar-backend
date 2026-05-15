package com.mugloar.dragontrainer.dto;

import java.util.Objects;

public record Reputation(
        Integer people,
        Integer state,
        Integer underworld
) {
    public Reputation {
        Objects.requireNonNull(people, "people is required");
        Objects.requireNonNull(state, "state is required");
        Objects.requireNonNull(underworld, "underworld is required");
    }
}
