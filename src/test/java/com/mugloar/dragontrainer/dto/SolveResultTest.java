package com.mugloar.dragontrainer.dto;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SolveResultTest {
    @Test
    void createsSuccessfulSolveResult() {
        SolveResult result = new SolveResult(
                true,
                3,
                178,
                150,
                150,
                6,
                "You successfully solved the mission!"
        );

        assertTrue(result.success());
        assertEquals(3, result.lives());
        assertEquals(178, result.gold());
        assertEquals(150, result.score());
        assertEquals(150, result.highScore());
        assertEquals(6, result.turn());
        assertEquals("You successfully solved the mission!", result.message());
    }

    @Test
    void createsFailedSolveResult() {
        SolveResult result = new SolveResult(
                false,
                3,
                178,
                150,
                150,
                6,
                "You failed the mission!"
        );

        assertFalse(result.success());
        assertEquals(3, result.lives());
        assertEquals(178, result.gold());
        assertEquals(150, result.score());
        assertEquals(150, result.highScore());
        assertEquals(6, result.turn());
        assertEquals("You failed the mission!", result.message());
    }

    @Test
    void rejectsMissingSuccess() {
        NullPointerException exception = assertThrows(NullPointerException.class, () -> new SolveResult(
                null,
                3,
                178,
                150,
                150,
                6,
                "You successfully solved the mission!"
            )
        );

        assertEquals("success is required", exception.getMessage());
    }

    @Test
    void rejectsMissingLives() {
        NullPointerException exception = assertThrows(NullPointerException.class, () -> new SolveResult(
                        true,
                        null,
                        178,
                        150,
                        150,
                        6,
                        "You successfully solved the mission!"
                )
        );

        assertEquals("lives is required", exception.getMessage());
    }

    @Test
    void rejectsMissingMessage() {
        NullPointerException exception = assertThrows(NullPointerException.class, () -> new SolveResult(
                        true,
                        3,
                        178,
                        150,
                        150,
                        6,
                        null
                )
        );

        assertEquals("message is required", exception.getMessage());
    }
}
