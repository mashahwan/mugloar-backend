package com.mugloar.dragontrainer.dto;

import java.util.Objects;

public record GameState(
        String gameId,
        Integer lives,
        Integer gold,
        Integer level,
        Integer score,
        Integer highScore,
        Integer turn
) {
    public GameState {
        Objects.requireNonNull(gameId, "gameId is required");
        Objects.requireNonNull(lives, "lives is required");
        Objects.requireNonNull(gold, "gold is required");
        Objects.requireNonNull(level, "level is required");
        Objects.requireNonNull(score, "score is required");
        Objects.requireNonNull(highScore, "highScore is required");
        Objects.requireNonNull(turn, "turn is required");
    }

    public boolean isGameOver() {
        return lives <= 0;
    }

    public boolean hasReachedScore(int targetScore) {
        return score >= targetScore;
    }

    public GameState withSolveResult(SolveResult result) {
        return new GameState(
                gameId,
                result.lives(),
                result.gold(),
                level,
                result.score(),
                result.highScore(),
                result.turn()
        );
    }

    public GameState withBuyResult(BuyResult result) {
        return new GameState(
                gameId,
                result.lives(),
                result.gold(),
                result.level(),
                score,
                highScore(),
                result.turn()
        );
    }
}
