package com.mugloar.dragontrainer.service;

import com.mugloar.dragontrainer.dto.Ad;
import com.mugloar.dragontrainer.dto.BuyResult;
import com.mugloar.dragontrainer.dto.GameRunResult;
import com.mugloar.dragontrainer.dto.GameState;
import com.mugloar.dragontrainer.dto.GameStepResult;
import com.mugloar.dragontrainer.dto.ShopItem;
import com.mugloar.dragontrainer.dto.SolveResult;
import com.mugloar.dragontrainer.service.state.GameStateStore;
import com.mugloar.dragontrainer.service.strategy.AdSelectionStrategy;
import com.mugloar.dragontrainer.service.strategy.ItemPurchaseStrategy;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class GameRunnerService {

    private final MugloarApiClient mugloarApiClient;
    private final GameStateStore gameStateStore;
    private final AdSelectionStrategy adSelectionStrategy;
    private final ItemPurchaseStrategy itemPurchaseStrategy;

    public GameRunnerService(
            MugloarApiClient mugloarApiClient,
            GameStateStore gameStateStore,
            AdSelectionStrategy adSelectionStrategy,
            ItemPurchaseStrategy itemPurchaseStrategy
    ) {
        this.mugloarApiClient = mugloarApiClient;
        this.gameStateStore = gameStateStore;
        this.adSelectionStrategy = adSelectionStrategy;
        this.itemPurchaseStrategy = itemPurchaseStrategy;
    }

    public GameStepResult runSingleStep() {
        GameState currentState = gameStateStore.getRequired();

        if (currentState.isGameOver()) {
            return GameStepResult.gameOver(currentState);
        }

        PurchaseAttempt purchaseAttempt = tryBuyingItem(currentState);
        GameState stateAfterPurchase = purchaseAttempt.state();

        if (stateAfterPurchase.isGameOver()) {
            return GameStepResult.gameOver(stateAfterPurchase);
        }

        List<Ad> ads = mugloarApiClient.getMessages(stateAfterPurchase.gameId());

        Optional<Ad> selectedAd = adSelectionStrategy.selectBestAd(ads, stateAfterPurchase);

        if (selectedAd.isEmpty()) {
            return GameStepResult.noSuitableAd(stateAfterPurchase);
        }

        SolveResult solveResult = mugloarApiClient.solveMessage(
                stateAfterPurchase.gameId(),
                selectedAd.get().adId()
        );

        GameState updatedState = stateAfterPurchase.withSolveResult(solveResult);

        gameStateStore.save(updatedState);

        return GameStepResult.solved(
                selectedAd.get(),
                solveResult,
                purchaseAttempt.purchasedItem(),
                purchaseAttempt.buyResult(),
                updatedState
        );
    }

    private PurchaseAttempt tryBuyingItem(GameState currentState) {
        List<ShopItem> shopItems = mugloarApiClient.getShopItems(currentState.gameId());

        Optional<ShopItem> selectedItem = itemPurchaseStrategy.selectItemToBuy(shopItems, currentState);

        if (selectedItem.isEmpty()) {
            return new PurchaseAttempt(null, null, currentState);
        }

        BuyResult buyResult = mugloarApiClient.buyItem(
                currentState.gameId(),
                selectedItem.get().id()
        );

        GameState updatedState = currentState.withBuyResult(buyResult);

        gameStateStore.save(updatedState);

        return new PurchaseAttempt(
                selectedItem.get(),
                buyResult,
                updatedState
        );
    }

    public GameRunResult runUntilFinished(int targetScore, int maxSteps) {
        List<GameStepResult> stepResults = new ArrayList<>();

        for (int step = 0; step < maxSteps; step++) {
            GameState currentState = gameStateStore.getRequired();

            if (currentState.hasReachedScore(targetScore)) {
                return new GameRunResult(
                        "target_reached",
                        stepResults.size(),
                        currentState,
                        stepResults
                );
            }

            if (currentState.isGameOver()) {
                return new GameRunResult(
                        "game_over",
                        stepResults.size(),
                        currentState,
                        stepResults
                );
            }

            GameStepResult stepResult = runSingleStep();
            stepResults.add(stepResult);

            GameState latestState = stepResult.state();

            if (latestState.hasReachedScore(targetScore)) {
                return new GameRunResult(
                        "target_reached",
                        stepResults.size(),
                        latestState,
                        stepResults
                );
            }

            if (latestState.isGameOver() || "game_over".equals(stepResult.status())) {
                return new GameRunResult(
                        "game_over",
                        stepResults.size(),
                        latestState,
                        stepResults
                );
            }

            if ("no_suitable_ad".equals(stepResult.status())) {
                return new GameRunResult(
                        "no_suitable_ad",
                        stepResults.size(),
                        latestState,
                        stepResults
                );
            }
        }

        GameState finalState = gameStateStore.getRequired();

        return new GameRunResult(
                "max_steps_reached",
                stepResults.size(),
                finalState,
                stepResults
        );
    }

    private record PurchaseAttempt(
            ShopItem purchasedItem,
            BuyResult buyResult,
            GameState state
    ) {
    }
}
