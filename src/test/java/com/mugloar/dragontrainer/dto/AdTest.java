package com.mugloar.dragontrainer.dto;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AdTest {
    @Test
    void createsAdWithAllFields() {
        Ad ad = new Ad(
                "ad123",
                "Help someone recover stolen chickens",
                50,
                4,
                null,
                "Walk in the park"
        );

        assertEquals("ad123", ad.adId());
        assertEquals("Help someone recover stolen chickens", ad.message());
        assertEquals(50, ad.reward());
        assertEquals(4, ad.expiresIn());
        assertNull(ad.encrypted());
        assertEquals("Walk in the park", ad.probability());
    }

    @Test
    void allowsMissingOptionalFields() {
        Ad ad = new Ad(
                "ad123",
                "Help someone",
                50,
                4,
                null,
                null
        );

        assertNull(ad.encrypted());
        assertNull(ad.probability());
    }

    @Test
    void detectsEncryptedAd() {
        Ad ad = new Ad(
                "ad123",
                "Help someone",
                50,
                4,
                "encrypted-ad",
                null
        );

        assertTrue(ad.isEncrypted());
    }

    @Test
    void detectsPrsentProbability() {
        Ad ad = new Ad(
                "ad123",
                "Help someone",
                50,
                4,
                null,
                "Sure thing"
        );

        assertTrue(ad.hasProbability());
    }

    @Test
    void treatsBlankProbabilityAsMissing() {
        Ad ad = new Ad(
                "ad123",
                "Help someone",
                50,
                4,
                null,
                " "
        );

        assertFalse(ad.hasProbability());
    }

    @Test
    void rejectsMissingAdId() {
        NullPointerException exception = assertThrows(NullPointerException.class, () -> new Ad(
                null,
                "Help someone",
                50,
                4,
                null,
                "Sure thing"
            )
        );

        assertEquals("adId is required", exception.getMessage());
    }

    @Test
    void rejectsMissingReward() {
        NullPointerException exception = assertThrows(NullPointerException.class, () -> new Ad(
                    "ad123",
                    "Help someone",
                    null,
                    4,
                    null,
                    "Sure thing"
                )
        );

        assertEquals("reward is required", exception.getMessage());
    }
}
