package com.mugloar.dragontrainer.dto;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ReputationTest {
    @Test
    void createsReputation() {
        Reputation reputation = new Reputation(
                1,
                -2,
                0
        );

        assertEquals(1, reputation.people());
        assertEquals(-2, reputation.state());
        assertEquals(0, reputation.underworld());
    }

    @Test
    void allowsNegativeReputationValues() {
        Reputation reputation = new Reputation(
                -5,
                -2,
                -3
        );

        assertEquals(-5, reputation.people());
        assertEquals(-2, reputation.state());
        assertEquals(-3, reputation.underworld());
    }

    @Test
    void rejectsMissingPeople() {
        NullPointerException exception = assertThrows(NullPointerException.class, () -> new Reputation(
                null,
                -2,
                0
            )
        );

        assertEquals("people is required", exception.getMessage());
    }

    @Test
    void rejectsMissingState() {
        NullPointerException exception = assertThrows(NullPointerException.class, () -> new Reputation(
                        1,
                        null,
                        0
                )
        );

        assertEquals("state is required", exception.getMessage());
    }

    @Test
    void rejectsMissingUnderworld() {
        NullPointerException exception = assertThrows(NullPointerException.class, () -> new Reputation(
                        1,
                        -2,
                        null
                )
        );

        assertEquals("underworld is required", exception.getMessage());
    }
}
