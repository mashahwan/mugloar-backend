package com.mugloar.dragontrainer.service.strategy;

import com.mugloar.dragontrainer.dto.Ad;
import com.mugloar.dragontrainer.dto.GameState;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class AdSelectionStrategyTest {

    private AdSelectionStrategy strategy;

    @BeforeEach
    void setUp() {
        strategy = new AdSelectionStrategy();
    }

    @Test
    void selectsBestAdBasedOnRewardAndProbability() {
        GameState state = gameStateWithLives(3);

        Ad lowRewardSafeAd = new Ad(
                "safe-low",
                "Easy but low reward",
                20,
                4,
                null,
                "Sure thing"
        );

        Ad highRewardRiskyAd = new Ad(
                "risky-high",
                "High reward but risky",
                200,
                4,
                null,
                "Suicide mission"
        );

        Ad balancedGoodAd = new Ad(
                "balanced-good",
                "Good reward and good chance",
                100,
                4,
                null,
                "Piece of cake"
        );

        Optional<Ad> selected = strategy.selectBestAd(
                List.of(lowRewardSafeAd, highRewardRiskyAd, balancedGoodAd),
                state
        );

        assertTrue(selected.isPresent());
        assertEquals("balanced-good", selected.get().adId());
    }

    @Test
    void skipsEncryptedAds() {
        GameState state = gameStateWithLives(3);

        Ad encryptedHighRewardAd = new Ad(
                "encrypted-high",
                "Encrypted high reward mission",
                500,
                4,
                "encrypted-value",
                "Sure thing"
        );

        Ad normalAd = new Ad(
                "normal",
                "Normal mission",
                50,
                4,
                null,
                "Piece of cake"
        );

        Optional<Ad> selected = strategy.selectBestAd(
                List.of(encryptedHighRewardAd, normalAd),
                state
        );

        assertTrue(selected.isPresent());
        assertEquals("normal", selected.get().adId());
    }

    @Test
    void avoidsRiskyAdsWhenOnlyOneLifeRemains() {
        GameState state = gameStateWithLives(1);

        Ad riskyHighRewardAd = new Ad(
                "risky-high",
                "High reward but too risky",
                500,
                4,
                null,
                "Risky"
        );

        Ad saferLowerRewardAd = new Ad(
                "safe-low",
                "Safer lower reward mission",
                40,
                4,
                null,
                "Walk in the park"
        );

        Optional<Ad> selected = strategy.selectBestAd(
                List.of(riskyHighRewardAd, saferLowerRewardAd),
                state
        );

        assertTrue(selected.isPresent());
        assertEquals("safe-low", selected.get().adId());
    }

    @Test
    void handlesMissingAndUnknownProbability() {
        GameState state = gameStateWithLives(3);

        Ad missingProbabilityAd = new Ad(
                "missing-probability",
                "Mission with missing probability",
                100,
                4,
                null,
                null
        );

        Ad unknownProbabilityAd = new Ad(
                "unknown-probability",
                "Mission with unknown probability label",
                120,
                4,
                null,
                "Probably maybe"
        );

        Ad knownSafeAd = new Ad(
                "known-safe",
                "Known safe mission",
                70,
                4,
                null,
                "Piece of cake"
        );

        Optional<Ad> selected = strategy.selectBestAd(
                List.of(missingProbabilityAd, unknownProbabilityAd, knownSafeAd),
                state
        );

        assertTrue(selected.isPresent());
        assertEquals("known-safe", selected.get().adId());
    }

    @Test
    void returnsEmptyWhenNoAdIsSuitable() {
        GameState state = gameStateWithLives(1);

        Ad encryptedAd = new Ad(
                "encrypted",
                "Encrypted mission",
                500,
                4,
                "encrypted-value",
                "Sure thing"
        );

        Ad riskyAd = new Ad(
                "risky",
                "Too risky mission",
                300,
                4,
                null,
                "Gamble"
        );

        Optional<Ad> selected = strategy.selectBestAd(
                List.of(encryptedAd, riskyAd),
                state
        );

        assertTrue(selected.isEmpty());
    }

    @Test
    void givesSmallBonusToAdsExpiringSoon() {
        GameState state = gameStateWithLives(3);

        Ad slightlyBetterLaterAd = new Ad(
                "later",
                "Slightly better but not urgent",
                50,
                4,
                null,
                "Piece of cake"
        );

        Ad expiringSoonAd = new Ad(
                "urgent",
                "Slightly lower value but expiring soon",
                47,
                1,
                null,
                "Piece of cake"
        );

        Optional<Ad> selected = strategy.selectBestAd(
                List.of(slightlyBetterLaterAd, expiringSoonAd),
                state
        );

        assertTrue(selected.isPresent());
        assertEquals("urgent", selected.get().adId());
    }

    private GameState gameStateWithLives(int lives) {
        return new GameState(
                "game123",
                lives,
                100,
                0,
                0,
                0,
                0
        );
    }
}