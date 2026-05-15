package com.mugloar.dragontrainer.service.strategy;

import com.mugloar.dragontrainer.dto.Ad;
import com.mugloar.dragontrainer.dto.GameState;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class AdSelectionStrategy {

    private static final double UNKNOWN_PROBABILITY_SCORE = 0.45;

    private static final Map<String, Double> PROBABILITY_SCORES = Map.of(
            "Sure thing", 1.00,
            "Piece of cake", 0.90,
            "Walk in the park", 0.80,
            "Quite likely", 0.70,
            "Hmmm....", 0.55,
            "Risky", 0.40,
            "Gamble", 0.30,
            "Rather detrimental", 0.15,
            "Suicide mission", 0.05
    );

    public Optional<Ad> selectBestAd(List<Ad> ads, GameState currentState) {
        return ads.stream()
                .filter(ad -> isSolvable(ad, currentState))
                .max(Comparator.comparingDouble(ad -> calculateScore(ad, currentState)));
    }

    private boolean isSolvable(Ad ad, GameState currentState) {
        if (ad.isEncrypted()) {
            return false;
        }

        double probabilityScore = probabilityScore(ad);

        if (currentState.lives() <= 1 && probabilityScore < 0.75) {
            return false;
        }

        if (currentState.lives() <= 2 && probabilityScore < 0.40) {
            return false;
        }

        return true;
    }

    private double calculateScore(Ad ad, GameState currentState) {
        double probabilityScore = probabilityScore(ad);
        double expectedValue = ad.reward() * probabilityScore;
        double urgencyBonus = urgencyBonus(ad);
        double lowLifeRiskPenalty = lowLifeRiskPenalty(probabilityScore, currentState);

        return expectedValue + urgencyBonus - lowLifeRiskPenalty;
    }

    private double probabilityScore(Ad ad) {
        if (!ad.hasProbability()) {
            return UNKNOWN_PROBABILITY_SCORE;
        }

        return PROBABILITY_SCORES.getOrDefault(ad.probability(), UNKNOWN_PROBABILITY_SCORE);
    }

    private double urgencyBonus(Ad ad) {
        if (ad.expiresIn() <= 1) {
            return 10.0;
        }

        if (ad.expiresIn() == 2) {
            return 5.0;
        }

        return 0.0;
    }

    private double lowLifeRiskPenalty(double probabilityScore, GameState currentState) {
        if (currentState.lives() >= 3) {
            return 0.0;
        }

        if (currentState.lives() == 2) {
            return (1.0 - probabilityScore) * 20.0;
        }

        return (1.0 - probabilityScore) * 50.0;
    }
}