package com.mugloar.dragontrainer.dto;

import java.util.List;

public record GameRunResult(
        String status,
        Integer steps,
        GameState finalState,
        List<GameStepResult> stepResults
) {
}
