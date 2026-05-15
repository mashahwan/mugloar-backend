package com.mugloar.dragontrainer.dto;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GameStateTest {
    @Test
    void detectsGameOverWhenLivesAreZero() {
        GameState state = new GameState(
                "gameId1",
                0,
                50,
                1,
                500,
                500,
                10
        );

        assertTrue(state.isGameOver());
    }

    @Test
    void doesNotDetectGameOverWhenLivesArePositive() {
        GameState state = new GameState(
                "gameId1",
                3,
                50,
                1,
                500,
                500,
                10
        );

        assertFalse(state.isGameOver());
    }

    @Test
    void detectsReachedTargetScore() {
        GameState state = new GameState(
                "gameId1",
                3,
                50,
                1,
                1000,
                1000,
                10
        );

        assertTrue(state.hasReachedScore(1000));
    }

    @Test
    void detectsWhenTargetScoreIsNotReached() {
        GameState state = new GameState(
                "gameId1",
                3,
                50,
                1,
                500,
                500,
                10
        );

        assertFalse(state.hasReachedScore(1000));
    }

    @Test
    void rejectsMissingGameId() {
        NullPointerException exception = assertThrows(NullPointerException.class, () -> new GameState(
                null,
                3,
                0,
                0,
                0,
                0,
                0
            )
        );

        assertEquals("gameId is required", exception.getMessage());
    }

    @Test
    void rejectsMissingLives() {
        NullPointerException exception = assertThrows(NullPointerException.class, () -> new GameState(
                        "gameId1",
                        null,
                        0,
                        0,
                        0,
                        0,
                        0
                )
        );

        assertEquals("lives is required", exception.getMessage());
    }

    @Test
    void updatesStateFromSolveResult() {
        GameState state = new GameState(
                "game123",
                3,
                0,
                2,
                0,
                0,
                0
        );

        SolveResult result = new SolveResult(
                true,
                3,
                80,
                80,
                100,
                1,
                "You successfully solved the mission!"
        );

        GameState updated = state.withSolveResult(result);

        assertEquals("game123", updated.gameId());
        assertEquals(3, updated.lives());
        assertEquals(80, updated.gold());
        assertEquals(2, updated.level());
        assertEquals(80, updated.score());
        assertEquals(100, updated.highScore());
        assertEquals(1, updated.turn());
    }

    @Test
    void updatesStateFromBuyResult() {
        GameState state = new GameState(
                "game123",
                2,
                100,
                0,
                250,
                300,
                5
        );

        BuyResult result = new BuyResult(
                true,
                50,
                3,
                1,
                6
        );

        GameState updated = state.withBuyResult(result);

        assertEquals("game123", updated.gameId());
        assertEquals(3, updated.lives());
        assertEquals(50, updated.gold());
        assertEquals(1, updated.level());
        assertEquals(250, updated.score());
        assertEquals(300, updated.highScore());
        assertEquals(6, updated.turn());
    }
}
