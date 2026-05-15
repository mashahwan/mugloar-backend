package com.mugloar.dragontrainer.dto;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BuyResultTest {
    @Test
    void createsSuccessfulBuyResult() {
        BuyResult result = new BuyResult(
                true,
                150,
                3,
                2,
                5
        );

        assertTrue(result.shoppingSuccess());
        assertEquals(150, result.gold());
        assertEquals(3, result.lives());
        assertEquals(2, result.level());
        assertEquals(5, result.turn());
    }

    @Test
    void createsFailedBuyResult() {
        BuyResult result = new BuyResult(
                false,
                150,
                3,
                2,
                5
        );

        assertFalse(result.shoppingSuccess());
        assertEquals(150, result.gold());
        assertEquals(3, result.lives());
        assertEquals(2, result.level());
        assertEquals(5, result.turn());
    }

    @Test
    void rejectsMissingShoppingSuccess() {
        NullPointerException exception = assertThrows(NullPointerException.class, () -> new BuyResult(
                null,
                150,
                3,
                2,
                5)
        );

        assertEquals("shoppingSuccess is required", exception.getMessage());
    }

    @Test
    void rejectsMissingGold() {
        NullPointerException exception = assertThrows(NullPointerException.class, () -> new BuyResult(
                true,
                null,
                3,
                2,
                5)
        );

        assertEquals("gold is required", exception.getMessage());
    }

    @Test
    void rejectsMissingLives() {
        NullPointerException exception = assertThrows(NullPointerException.class, () -> new BuyResult(
                true,
                150,
                null,
                2,
                5)
        );

        assertEquals("lives is required", exception.getMessage());
    }
}
