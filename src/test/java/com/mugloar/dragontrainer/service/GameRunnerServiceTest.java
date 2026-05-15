package com.mugloar.dragontrainer.service;

import com.mugloar.dragontrainer.dto.Ad;
import com.mugloar.dragontrainer.dto.BuyResult;
import com.mugloar.dragontrainer.dto.GameRunResult;
import com.mugloar.dragontrainer.dto.GameState;
import com.mugloar.dragontrainer.dto.GameStepResult;
import com.mugloar.dragontrainer.dto.ShopItem;
import com.mugloar.dragontrainer.dto.SolveResult;
import com.mugloar.dragontrainer.exception.MugloarGameOverException;
import com.mugloar.dragontrainer.service.state.GameStateStore;
import com.mugloar.dragontrainer.service.strategy.AdSelectionStrategy;
import com.mugloar.dragontrainer.service.strategy.ItemPurchaseStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

class GameRunnerServiceTest {

    private MugloarApiClient mugloarApiClient;
    private GameStateStore gameStateStore;
    private AdSelectionStrategy adSelectionStrategy;
    private ItemPurchaseStrategy itemPurchaseStrategy;
    private GameRunnerService gameRunnerService;

    @BeforeEach
    void setUp() {
        mugloarApiClient = mock(MugloarApiClient.class);
        gameStateStore = mock(GameStateStore.class);
        adSelectionStrategy = mock(AdSelectionStrategy.class);
        itemPurchaseStrategy = mock(ItemPurchaseStrategy.class);

        gameRunnerService = new GameRunnerService(
                mugloarApiClient,
                gameStateStore,
                adSelectionStrategy,
                itemPurchaseStrategy
        );
    }

    @Test
    void returnsGameOverWhenCurrentStateHasNoLives() {
        GameState gameOverState = new GameState(
                "game123",
                0,
                100,
                0,
                500,
                500,
                10
        );

        when(gameStateStore.getRequired()).thenReturn(gameOverState);

        GameStepResult result = gameRunnerService.runSingleStep();

        assertEquals("game_over", result.status());
        assertEquals(gameOverState, result.state());

        verify(gameStateStore).getRequired();
        verifyNoInteractions(mugloarApiClient);
        verifyNoInteractions(adSelectionStrategy);
        verifyNoInteractions(itemPurchaseStrategy);
    }

    @Test
    void runsSingleStepAndSolvesSelectedAd() {
        GameState currentState = new GameState(
                "game123",
                3,
                100,
                1,
                250,
                300,
                5
        );

        List<ShopItem> shopItems = List.of(
                new ShopItem("hpot", "Healing potion", 50)
        );

        Ad selectedAd = new Ad(
                "ad123",
                "Help someone recover stolen chickens",
                80,
                4,
                null,
                "Piece of cake"
        );

        List<Ad> ads = List.of(selectedAd);

        SolveResult solveResult = new SolveResult(
                true,
                3,
                180,
                330,
                330,
                6,
                "You successfully solved the mission!"
        );

        when(gameStateStore.getRequired()).thenReturn(currentState);
        when(mugloarApiClient.getShopItems("game123")).thenReturn(shopItems);
        when(itemPurchaseStrategy.selectItemToBuy(shopItems, currentState)).thenReturn(Optional.empty());
        when(mugloarApiClient.getMessages("game123")).thenReturn(ads);
        when(adSelectionStrategy.selectBestAd(ads, currentState)).thenReturn(Optional.of(selectedAd));
        when(mugloarApiClient.solveMessage("game123", "ad123")).thenReturn(solveResult);

        GameStepResult result = gameRunnerService.runSingleStep();

        assertEquals("solved", result.status());
        assertEquals(selectedAd, result.selectedAd());
        assertEquals(solveResult, result.solveResult());
        assertNull(result.purchasedItem());
        assertNull(result.buyResult());

        assertEquals("game123", result.state().gameId());
        assertEquals(3, result.state().lives());
        assertEquals(180, result.state().gold());
        assertEquals(1, result.state().level());
        assertEquals(330, result.state().score());
        assertEquals(330, result.state().highScore());
        assertEquals(6, result.state().turn());

        verify(gameStateStore).getRequired();
        verify(mugloarApiClient).getShopItems("game123");
        verify(itemPurchaseStrategy).selectItemToBuy(shopItems, currentState);
        verify(mugloarApiClient).getMessages("game123");
        verify(adSelectionStrategy).selectBestAd(ads, currentState);
        verify(mugloarApiClient).solveMessage("game123", "ad123");

        verify(gameStateStore).save(argThat(updated ->
                updated.gameId().equals("game123")
                        && updated.lives().equals(3)
                        && updated.gold().equals(180)
                        && updated.level().equals(1)
                        && updated.score().equals(330)
                        && updated.highScore().equals(330)
                        && updated.turn().equals(6)
        ));
    }

    @Test
    void buysItemBeforeSolvingWhenStrategySelectsItem() {
        GameState currentState = new GameState(
                "game123",
                1,
                100,
                0,
                250,
                300,
                5
        );

        ShopItem healingPotion = new ShopItem(
                "hpot",
                "Healing potion",
                50
        );

        List<ShopItem> shopItems = List.of(healingPotion);

        BuyResult buyResult = new BuyResult(
                true,
                50,
                2,
                0,
                6
        );

        GameState stateAfterPurchase = currentState.withBuyResult(buyResult);

        Ad selectedAd = new Ad(
                "ad123",
                "Help someone recover stolen chickens",
                80,
                4,
                null,
                "Piece of cake"
        );

        List<Ad> ads = List.of(selectedAd);

        SolveResult solveResult = new SolveResult(
                true,
                2,
                130,
                330,
                330,
                7,
                "You successfully solved the mission!"
        );

        when(gameStateStore.getRequired()).thenReturn(currentState);
        when(mugloarApiClient.getShopItems("game123")).thenReturn(shopItems);
        when(itemPurchaseStrategy.selectItemToBuy(shopItems, currentState)).thenReturn(Optional.of(healingPotion));
        when(mugloarApiClient.buyItem("game123", "hpot")).thenReturn(buyResult);
        when(mugloarApiClient.getMessages("game123")).thenReturn(ads);
        when(adSelectionStrategy.selectBestAd(ads, stateAfterPurchase)).thenReturn(Optional.of(selectedAd));
        when(mugloarApiClient.solveMessage("game123", "ad123")).thenReturn(solveResult);

        GameStepResult result = gameRunnerService.runSingleStep();

        assertEquals("solved", result.status());
        assertEquals(healingPotion, result.purchasedItem());
        assertEquals(buyResult, result.buyResult());
        assertEquals(selectedAd, result.selectedAd());
        assertEquals(solveResult, result.solveResult());

        assertEquals("game123", result.state().gameId());
        assertEquals(2, result.state().lives());
        assertEquals(130, result.state().gold());
        assertEquals(0, result.state().level());
        assertEquals(330, result.state().score());
        assertEquals(330, result.state().highScore());
        assertEquals(7, result.state().turn());

        verify(gameStateStore).getRequired();
        verify(mugloarApiClient).getShopItems("game123");
        verify(itemPurchaseStrategy).selectItemToBuy(shopItems, currentState);
        verify(mugloarApiClient).buyItem("game123", "hpot");
        verify(mugloarApiClient).getMessages("game123");
        verify(adSelectionStrategy).selectBestAd(ads, stateAfterPurchase);
        verify(mugloarApiClient).solveMessage("game123", "ad123");

        verify(gameStateStore).save(argThat(updated ->
                updated.gameId().equals("game123")
                        && updated.lives().equals(2)
                        && updated.gold().equals(50)
                        && updated.level().equals(0)
                        && updated.score().equals(250)
                        && updated.highScore().equals(300)
                        && updated.turn().equals(6)
        ));

        verify(gameStateStore).save(argThat(updated ->
                updated.gameId().equals("game123")
                        && updated.lives().equals(2)
                        && updated.gold().equals(130)
                        && updated.level().equals(0)
                        && updated.score().equals(330)
                        && updated.highScore().equals(330)
                        && updated.turn().equals(7)
        ));
    }

    @Test
    void returnsNoSuitableAdWhenStrategySelectsNothing() {
        GameState currentState = new GameState(
                "game123",
                1,
                100,
                0,
                250,
                300,
                5
        );

        List<ShopItem> shopItems = List.of(
                new ShopItem("hpot", "Healing potion", 50)
        );

        List<Ad> ads = List.of(
                new Ad(
                        "risky",
                        "Too risky mission",
                        500,
                        4,
                        null,
                        "Suicide mission"
                )
        );

        when(gameStateStore.getRequired()).thenReturn(currentState);
        when(mugloarApiClient.getShopItems("game123")).thenReturn(shopItems);
        when(itemPurchaseStrategy.selectItemToBuy(shopItems, currentState)).thenReturn(Optional.empty());
        when(mugloarApiClient.getMessages("game123")).thenReturn(ads);
        when(adSelectionStrategy.selectBestAd(ads, currentState)).thenReturn(Optional.empty());

        GameStepResult result = gameRunnerService.runSingleStep();

        assertEquals("no_suitable_ad", result.status());
        assertEquals(currentState, result.state());

        verify(gameStateStore).getRequired();
        verify(mugloarApiClient).getShopItems("game123");
        verify(itemPurchaseStrategy).selectItemToBuy(shopItems, currentState);
        verify(mugloarApiClient).getMessages("game123");
        verify(adSelectionStrategy).selectBestAd(ads, currentState);

        verify(mugloarApiClient, never()).solveMessage(any(), any());
        verify(gameStateStore, never()).save(any());
    }

    @Test
    void propagatesGameOverExceptionWhenHelperApiReportsGameOverDuringSolve() {
        GameState currentState = new GameState(
                "game123",
                1,
                100,
                0,
                250,
                300,
                5
        );

        List<ShopItem> shopItems = List.of(
                new ShopItem("hpot", "Healing potion", 50)
        );

        Ad selectedAd = new Ad(
                "ad123",
                "Mission that triggers remote game over",
                80,
                4,
                null,
                "Piece of cake"
        );

        List<Ad> ads = List.of(selectedAd);

        when(gameStateStore.getRequired()).thenReturn(currentState);
        when(mugloarApiClient.getShopItems("game123")).thenReturn(shopItems);
        when(itemPurchaseStrategy.selectItemToBuy(shopItems, currentState)).thenReturn(Optional.empty());
        when(mugloarApiClient.getMessages("game123")).thenReturn(ads);
        when(adSelectionStrategy.selectBestAd(ads, currentState)).thenReturn(Optional.of(selectedAd));
        when(mugloarApiClient.solveMessage("game123", "ad123"))
                .thenThrow(new MugloarGameOverException("Game Over"));

        MugloarGameOverException exception = assertThrows(
                MugloarGameOverException.class,
                () -> gameRunnerService.runSingleStep()
        );

        assertEquals("Game Over", exception.getMessage());

        verify(gameStateStore).getRequired();
        verify(mugloarApiClient).getShopItems("game123");
        verify(itemPurchaseStrategy).selectItemToBuy(shopItems, currentState);
        verify(mugloarApiClient).getMessages("game123");
        verify(adSelectionStrategy).selectBestAd(ads, currentState);
        verify(mugloarApiClient).solveMessage("game123", "ad123");

        verify(gameStateStore, never()).save(any());
    }

    @Test
    void runUntilFinishedReturnsTargetReachedWhenCurrentScoreAlreadyReachedTarget() {
        GameState currentState = new GameState(
                "game123",
                3,
                500,
                0,
                1000,
                1000,
                20
        );

        when(gameStateStore.getRequired()).thenReturn(currentState);

        GameRunResult result = gameRunnerService.runUntilFinished(1000, 100);

        assertEquals("target_reached", result.status());
        assertEquals(0, result.steps());
        assertEquals(currentState, result.finalState());
        assertTrue(result.stepResults().isEmpty());

        verify(gameStateStore).getRequired();
        verifyNoInteractions(mugloarApiClient);
        verifyNoInteractions(adSelectionStrategy);
        verifyNoInteractions(itemPurchaseStrategy);
    }

    @Test
    void runUntilFinishedReturnsMaxStepsReachedWhenLimitIsReached() {
        GameState initialState = new GameState(
                "game123",
                3,
                100,
                0,
                0,
                0,
                0
        );

        GameState afterFirstStep = new GameState(
                "game123",
                3,
                180,
                0,
                80,
                80,
                1
        );

        GameState afterSecondStep = new GameState(
                "game123",
                3,
                260,
                0,
                160,
                160,
                2
        );

        List<ShopItem> shopItems = List.of();

        Ad firstAd = new Ad(
                "ad1",
                "First mission",
                80,
                4,
                null,
                "Piece of cake"
        );

        Ad secondAd = new Ad(
                "ad2",
                "Second mission",
                80,
                4,
                null,
                "Piece of cake"
        );

        SolveResult firstSolveResult = new SolveResult(
                true,
                3,
                180,
                80,
                80,
                1,
                "Success"
        );

        SolveResult secondSolveResult = new SolveResult(
                true,
                3,
                260,
                160,
                160,
                2,
                "Success"
        );

        when(gameStateStore.getRequired())
                .thenReturn(initialState)
                .thenReturn(initialState)
                .thenReturn(afterFirstStep)
                .thenReturn(afterFirstStep)
                .thenReturn(afterSecondStep);

        when(mugloarApiClient.getShopItems("game123")).thenReturn(shopItems);
        when(itemPurchaseStrategy.selectItemToBuy(any(), any())).thenReturn(Optional.empty());

        when(mugloarApiClient.getMessages("game123"))
                .thenReturn(List.of(firstAd))
                .thenReturn(List.of(secondAd));

        when(adSelectionStrategy.selectBestAd(List.of(firstAd), initialState))
                .thenReturn(Optional.of(firstAd));

        when(adSelectionStrategy.selectBestAd(List.of(secondAd), afterFirstStep))
                .thenReturn(Optional.of(secondAd));

        when(mugloarApiClient.solveMessage("game123", "ad1")).thenReturn(firstSolveResult);
        when(mugloarApiClient.solveMessage("game123", "ad2")).thenReturn(secondSolveResult);

        GameRunResult result = gameRunnerService.runUntilFinished(1000, 2);

        assertEquals("max_steps_reached", result.status());
        assertEquals(2, result.steps());
        assertEquals(afterSecondStep, result.finalState());
        assertEquals(2, result.stepResults().size());

        verify(mugloarApiClient).solveMessage("game123", "ad1");
        verify(mugloarApiClient).solveMessage("game123", "ad2");
    }

    @Test
    void runUntilFinishedReturnsTargetReachedAfterSuccessfulStep() {
        GameState initialState = new GameState(
                "game123",
                3,
                100,
                0,
                900,
                900,
                5
        );

        GameState finalState = new GameState(
                "game123",
                3,
                250,
                0,
                1050,
                1050,
                6
        );

        List<ShopItem> shopItems = List.of();

        Ad selectedAd = new Ad(
                "ad123",
                "Mission that reaches target",
                150,
                4,
                null,
                "Piece of cake"
        );

        SolveResult solveResult = new SolveResult(
                true,
                3,
                250,
                1050,
                1050,
                6,
                "You successfully solved the mission!"
        );

        when(gameStateStore.getRequired())
                .thenReturn(initialState)
                .thenReturn(initialState);

        when(mugloarApiClient.getShopItems("game123")).thenReturn(shopItems);
        when(itemPurchaseStrategy.selectItemToBuy(shopItems, initialState)).thenReturn(Optional.empty());
        when(mugloarApiClient.getMessages("game123")).thenReturn(List.of(selectedAd));
        when(adSelectionStrategy.selectBestAd(List.of(selectedAd), initialState)).thenReturn(Optional.of(selectedAd));
        when(mugloarApiClient.solveMessage("game123", "ad123")).thenReturn(solveResult);

        GameRunResult result = gameRunnerService.runUntilFinished(1000, 100);

        assertEquals("target_reached", result.status());
        assertEquals(1, result.steps());
        assertEquals(finalState, result.finalState());
        assertEquals(1, result.stepResults().size());
        assertEquals("solved", result.stepResults().get(0).status());

        verify(gameStateStore).save(finalState);
    }

    @Test
    void runUntilFinishedStopsWhenNoSuitableAdExists() {
        GameState currentState = new GameState(
                "game123",
                1,
                100,
                0,
                500,
                500,
                10
        );

        List<ShopItem> shopItems = List.of();

        Ad riskyAd = new Ad(
                "risky",
                "Too risky mission",
                500,
                4,
                null,
                "Suicide mission"
        );

        List<Ad> ads = List.of(riskyAd);

        when(gameStateStore.getRequired())
                .thenReturn(currentState)
                .thenReturn(currentState);

        when(mugloarApiClient.getShopItems("game123")).thenReturn(shopItems);
        when(itemPurchaseStrategy.selectItemToBuy(shopItems, currentState)).thenReturn(Optional.empty());
        when(mugloarApiClient.getMessages("game123")).thenReturn(ads);
        when(adSelectionStrategy.selectBestAd(ads, currentState)).thenReturn(Optional.empty());

        GameRunResult result = gameRunnerService.runUntilFinished(1000, 100);

        assertEquals("no_suitable_ad", result.status());
        assertEquals(1, result.steps());
        assertEquals(currentState, result.finalState());
        assertEquals(1, result.stepResults().size());
        assertEquals("no_suitable_ad", result.stepResults().get(0).status());

        verify(mugloarApiClient, never()).solveMessage(any(), any());
    }

    @Test
    void runUntilFinishedStopsWhenCurrentStateIsGameOver() {
        GameState gameOverState = new GameState(
                "game123",
                0,
                100,
                0,
                500,
                500,
                10
        );

        when(gameStateStore.getRequired()).thenReturn(gameOverState);

        GameRunResult result = gameRunnerService.runUntilFinished(1000, 100);

        assertEquals("game_over", result.status());
        assertEquals(0, result.steps());
        assertEquals(gameOverState, result.finalState());
        assertTrue(result.stepResults().isEmpty());

        verify(gameStateStore).getRequired();
        verifyNoInteractions(mugloarApiClient);
        verifyNoInteractions(adSelectionStrategy);
        verifyNoInteractions(itemPurchaseStrategy);
    }
}
