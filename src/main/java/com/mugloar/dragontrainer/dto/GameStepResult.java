package com.mugloar.dragontrainer.dto;

public record GameStepResult(
        String status,
        Ad selectedAd,
        SolveResult solveResult,
        ShopItem purchasedItem,
        BuyResult buyResult,
        GameState state
) {
    public static GameStepResult solved(
            Ad selectedAd,
            SolveResult solveResult,
            ShopItem purchasedItem,
            BuyResult buyResult,
            GameState state
    ) {
        return new GameStepResult(
                "solved",
                selectedAd,
                solveResult,
                purchasedItem,
                buyResult,
                state
        );
    }

    public static GameStepResult noSuitableAd(GameState state) {
        return new GameStepResult(
                "no_suitable_ad",
                null,
                null,
                null,
                null,
                state
        );
    }

    public static GameStepResult gameOver(GameState state) {
        return new GameStepResult(
                "game_over",
                null,
                null,
                null,
                null,
                state
        );
    }
}
