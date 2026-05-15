package com.mugloar.dragontrainer.controller;

import com.mugloar.dragontrainer.dto.Ad;
import com.mugloar.dragontrainer.dto.BuyResult;
import com.mugloar.dragontrainer.dto.GameRunResult;
import com.mugloar.dragontrainer.dto.GameState;
import com.mugloar.dragontrainer.dto.GameStepResult;
import com.mugloar.dragontrainer.dto.Reputation;
import com.mugloar.dragontrainer.dto.SolveResult;
import com.mugloar.dragontrainer.dto.ShopItem;
import com.mugloar.dragontrainer.exception.GameStateException;
import com.mugloar.dragontrainer.exception.MugloarApiException;
import com.mugloar.dragontrainer.exception.MugloarGameOverException;
import com.mugloar.dragontrainer.service.GameRunnerService;
import com.mugloar.dragontrainer.service.MugloarApiClient;
import com.mugloar.dragontrainer.service.state.GameStateStore;
import com.mugloar.dragontrainer.config.WebConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import org.springframework.context.annotation.Import;

import java.util.List;

@WebMvcTest(GameController.class)
@Import(WebConfig.class)
public class GameControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GameStateStore gameStateStore;

    @MockitoBean
    private MugloarApiClient mugloarApiClient;

    @MockitoBean
    private GameRunnerService gameRunnerService;

    @Test
    void startGame() throws Exception {
        GameState gameState = new GameState(
                "game123",
                3,
                0,
                0,
                0,
                0,
                0
        );

        when(mugloarApiClient.startGame()).thenReturn(gameState);

        mockMvc.perform(post("/api/game/start"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.gameId", is("game123")))
                .andExpect(jsonPath("$.data.lives", is(3)))
                .andExpect(jsonPath("$.data.gold", is(0)))
                .andExpect(jsonPath("$.data.level", is(0)))
                .andExpect(jsonPath("$.data.score", is(0)))
                .andExpect(jsonPath("$.data.highScore", is(0)))
                .andExpect(jsonPath("$.data.turn", is(0)));

        verify(mugloarApiClient).startGame();
        verify(gameStateStore).save(gameState);
    }

    @Test
    void getsCurrentGameState() throws Exception {
        GameState gameState = new GameState(
                "game123",
                3,
                100,
                1,
                250,
                300,
                7
        );

        when(gameStateStore.getRequired()).thenReturn(gameState);

        mockMvc.perform(get("/api/game/state"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.gameId", is("game123")))
                .andExpect(jsonPath("$.data.lives", is(3)))
                .andExpect(jsonPath("$.data.gold", is(100)))
                .andExpect(jsonPath("$.data.level", is(1)))
                .andExpect(jsonPath("$.data.score", is(250)))
                .andExpect(jsonPath("$.data.highScore", is(300)))
                .andExpect(jsonPath("$.data.turn", is(7)));

        verify(gameStateStore).getRequired();
    }

    @Test
    void getsMessagesForCurrentGame() throws Exception {
        GameState gameState = new GameState(
                "game123",
                3,
                100,
                1,
                250,
                300,
                7
        );

        List<Ad> messages = List.of(
                new Ad(
                        "ad123",
                        "Help someone recover stolen chickens",
                        50,
                        4,
                        null,
                        "Walk in the park"
                ),
                new Ad(
                        "ad456",
                        "Convince a neighbour to return land",
                        120,
                        2,
                        null,
                        "Gamble"
                )
        );

        when(gameStateStore.getRequired()).thenReturn(gameState);
        when(mugloarApiClient.getMessages("game123")).thenReturn(messages);

        mockMvc.perform(get("/api/game/messages"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].adId", is("ad123")))
                .andExpect(jsonPath("$.data[0].message", is("Help someone recover stolen chickens")))
                .andExpect(jsonPath("$.data[0].reward", is(50)))
                .andExpect(jsonPath("$.data[0].expiresIn", is(4)))
                .andExpect(jsonPath("$.data[0].probability", is("Walk in the park")))
                .andExpect(jsonPath("$.data[1].adId", is("ad456")))
                .andExpect(jsonPath("$.data[1].reward", is(120)))
                .andExpect(jsonPath("$.data[1].probability", is("Gamble")));

        verify(gameStateStore).getRequired();
        verify(mugloarApiClient).getMessages("game123");
    }

    @Test
    void getsShopItemsForCurrentGame() throws Exception {
        GameState gameState = new GameState(
                "game123",
                3,
                100,
                1,
                250,
                300,
                7
        );

        List<ShopItem> shopItems = List.of(
                new ShopItem(
                        "hpot",
                        "Healing potion",
                        50
                ),
                new ShopItem(
                        "cs",
                        "Claw Sharpening",
                        100
                )
        );

        when(gameStateStore.getRequired()).thenReturn(gameState);
        when(mugloarApiClient.getShopItems("game123")).thenReturn(shopItems);

        mockMvc.perform(get("/api/game/shop"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].id", is("hpot")))
                .andExpect(jsonPath("$.data[0].name", is("Healing potion")))
                .andExpect(jsonPath("$.data[0].cost", is(50)))
                .andExpect(jsonPath("$.data[1].id", is("cs")))
                .andExpect(jsonPath("$.data[1].name", is("Claw Sharpening")))
                .andExpect(jsonPath("$.data[1].cost", is(100)));

        verify(gameStateStore).getRequired();
        verify(mugloarApiClient).getShopItems("game123");
    }

    @Test
    void buysItemForCurrentGame() throws Exception {
        GameState currentState = new GameState(
                "game123",
                2,
                100,
                0,
                250,
                300,
                5
        );

        BuyResult buyResult = new BuyResult(
                true,
                50,
                3,
                1,
                6
        );

        when(gameStateStore.getRequired()).thenReturn(currentState);
        when(mugloarApiClient.buyItem("game123", "hpot")).thenReturn(buyResult);

        mockMvc.perform(post("/api/game/shop/buy")
                        .contentType("application/json")
                        .content("""
                            {
                              "itemId": "hpot"
                            }
                            """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.purchase.shoppingSuccess", is(true)))
                .andExpect(jsonPath("$.data.purchase.gold", is(50)))
                .andExpect(jsonPath("$.data.purchase.lives", is(3)))
                .andExpect(jsonPath("$.data.purchase.level", is(1)))
                .andExpect(jsonPath("$.data.purchase.turn", is(6)))
                .andExpect(jsonPath("$.data.state.gameId", is("game123")))
                .andExpect(jsonPath("$.data.state.lives", is(3)))
                .andExpect(jsonPath("$.data.state.gold", is(50)))
                .andExpect(jsonPath("$.data.state.level", is(1)))
                .andExpect(jsonPath("$.data.state.score", is(250)))
                .andExpect(jsonPath("$.data.state.highScore", is(300)))
                .andExpect(jsonPath("$.data.state.turn", is(6)));

        verify(gameStateStore).getRequired();
        verify(mugloarApiClient).buyItem("game123", "hpot");

        verify(gameStateStore).save(argThat(updated ->
                updated.gameId().equals("game123")
                        && updated.lives().equals(3)
                        && updated.gold().equals(50)
                        && updated.level().equals(1)
                        && updated.score().equals(250)
                        && updated.highScore().equals(300)
                        && updated.turn().equals(6)
        ));
    }

    @Test
    void rejectsBlankItemIdWhenBuyingItem() throws Exception {
        mockMvc.perform(post("/api/game/shop/buy")
                        .contentType("application/json")
                        .content("""
                            {
                              "itemId": ""
                            }
                            """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code", is("VALIDATION_ERROR")))
                .andExpect(jsonPath("$.error.message", is("itemId is required")));
    }

    @Test
    void getsReputationForCurrentGame() throws Exception {
        GameState gameState = new GameState(
                "game123",
                3,
                100,
                1,
                250,
                300,
                7
        );

        Reputation reputation = new Reputation(
                1,
                -2,
                0
        );

        when(gameStateStore.getRequired()).thenReturn(gameState);
        when(mugloarApiClient.getReputation("game123")).thenReturn(reputation);

        mockMvc.perform(get("/api/game/reputation"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.people", is(1)))
                .andExpect(jsonPath("$.data.state", is(-2)))
                .andExpect(jsonPath("$.data.underworld", is(0)));

        verify(gameStateStore).getRequired();
        verify(mugloarApiClient).getReputation("game123");
    }

    @Test
    void returnsNotFoundWhenGettingStateWithoutActiveGame() throws Exception {
        when(gameStateStore.getRequired())
                .thenThrow(new GameStateException("No active game. Start a game first."));

        mockMvc.perform(get("/api/game/state"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error.code", is("NO_ACTIVE_GAME")))
                .andExpect(jsonPath("$.error.message", is("No active game. Start a game first.")));

        verify(gameStateStore).getRequired();
    }

    @Test
    void returnsBadGatewayWhenMugloarApiFails() throws Exception {
        GameState gameState = new GameState(
                "game123",
                3,
                100,
                1,
                250,
                300,
                7
        );

        when(gameStateStore.getRequired()).thenReturn(gameState);
        when(mugloarApiClient.getMessages("game123"))
                .thenThrow(new MugloarApiException("Helper API failed."));

        mockMvc.perform(get("/api/game/messages"))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.error.code", is("MUGLOAR_API_ERROR")))
                .andExpect(jsonPath("$.error.message", is("Failed to communicate with Mugloar helper API.")));

        verify(gameStateStore).getRequired();
        verify(mugloarApiClient).getMessages("game123");
    }

    @Test
    void returnsGoneWhenMugloarGameIsOver() throws Exception {
        GameState gameState = new GameState(
                "game123",
                0,
                100,
                1,
                250,
                300,
                7
        );

        when(gameStateStore.getRequired()).thenReturn(gameState);
        when(mugloarApiClient.getMessages("game123"))
                .thenThrow(new MugloarGameOverException("Game Over"));

        mockMvc.perform(get("/api/game/messages"))
                .andExpect(status().isGone())
                .andExpect(jsonPath("$.error.code", is("GAME_OVER")))
                .andExpect(jsonPath("$.error.message", is("Game Over")));

        verify(gameStateStore).getRequired();
        verify(mugloarApiClient).getMessages("game123");
    }

    @Test
    void solvesAdForCurrentGame() throws Exception {
        GameState currentState = new GameState(
                "game123",
                3,
                100,
                2,
                250,
                300,
                5
        );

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
        when(mugloarApiClient.solveMessage("game123", "ad123")).thenReturn(solveResult);

        mockMvc.perform(post("/api/game/messages/solve")
                        .contentType("application/json")
                        .content("""
                            {
                              "adId": "ad123"
                            }
                            """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.solve.success", is(true)))
                .andExpect(jsonPath("$.data.solve.lives", is(3)))
                .andExpect(jsonPath("$.data.solve.gold", is(180)))
                .andExpect(jsonPath("$.data.solve.score", is(330)))
                .andExpect(jsonPath("$.data.solve.highScore", is(330)))
                .andExpect(jsonPath("$.data.solve.turn", is(6)))
                .andExpect(jsonPath("$.data.solve.message", is("You successfully solved the mission!")))
                .andExpect(jsonPath("$.data.state.gameId", is("game123")))
                .andExpect(jsonPath("$.data.state.lives", is(3)))
                .andExpect(jsonPath("$.data.state.gold", is(180)))
                .andExpect(jsonPath("$.data.state.level", is(2)))
                .andExpect(jsonPath("$.data.state.score", is(330)))
                .andExpect(jsonPath("$.data.state.highScore", is(330)))
                .andExpect(jsonPath("$.data.state.turn", is(6)));

        verify(gameStateStore).getRequired();
        verify(mugloarApiClient).solveMessage("game123", "ad123");

        verify(gameStateStore).save(argThat(updated ->
                updated.gameId().equals("game123")
                        && updated.lives().equals(3)
                        && updated.gold().equals(180)
                        && updated.level().equals(2)
                        && updated.score().equals(330)
                        && updated.highScore().equals(330)
                        && updated.turn().equals(6)
        ));
    }

    @Test
    void rejectsBlankAdIdWhenSolvingAd() throws Exception {
        mockMvc.perform(post("/api/game/messages/solve")
                        .contentType("application/json")
                        .content("""
                            {
                              "adId": ""
                            }
                            """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code", is("VALIDATION_ERROR")))
                .andExpect(jsonPath("$.error.message", is("adId is required")));
    }

    @Test
    void runsSingleGameStep() throws Exception {
        Ad selectedAd = new Ad(
                "ad123",
                "Help someone recover stolen chickens",
                80,
                4,
                null,
                "Piece of cake"
        );

        SolveResult solveResult = new SolveResult(
                true,
                3,
                180,
                330,
                330,
                6,
                "You successfully solved the mission!"
        );

        GameState updatedState = new GameState(
                "game123",
                3,
                180,
                1,
                330,
                330,
                6
        );

        GameStepResult stepResult = GameStepResult.solved(
                selectedAd,
                solveResult,
                null,
                null,
                updatedState
        );

        when(gameRunnerService.runSingleStep()).thenReturn(stepResult);

        mockMvc.perform(post("/api/game/step"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status", is("solved")))
                .andExpect(jsonPath("$.data.selectedAd.adId", is("ad123")))
                .andExpect(jsonPath("$.data.selectedAd.reward", is(80)))
                .andExpect(jsonPath("$.data.solveResult.success", is(true)))
                .andExpect(jsonPath("$.data.solveResult.score", is(330)))
                .andExpect(jsonPath("$.data.state.gameId", is("game123")))
                .andExpect(jsonPath("$.data.state.score", is(330)))
                .andExpect(jsonPath("$.data.state.turn", is(6)));

        verify(gameRunnerService).runSingleStep();
    }

    @Test
    void runsGameUntilFinished() throws Exception {
        GameState finalState = new GameState(
                "game123",
                2,
                400,
                1,
                1050,
                1050,
                20
        );

        GameRunResult runResult = new GameRunResult(
                "target_reached",
                18,
                finalState,
                List.of()
        );

        when(gameRunnerService.runUntilFinished(1000, 100)).thenReturn(runResult);

        mockMvc.perform(post("/api/game/run")
                        .contentType("application/json")
                        .content("""
                            {
                              "targetScore": 1000,
                              "maxSteps": 100
                            }
                            """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status", is("target_reached")))
                .andExpect(jsonPath("$.data.steps", is(18)))
                .andExpect(jsonPath("$.data.finalState.gameId", is("game123")))
                .andExpect(jsonPath("$.data.finalState.lives", is(2)))
                .andExpect(jsonPath("$.data.finalState.gold", is(400)))
                .andExpect(jsonPath("$.data.finalState.score", is(1050)))
                .andExpect(jsonPath("$.data.finalState.highScore", is(1050)))
                .andExpect(jsonPath("$.data.finalState.turn", is(20)));

        verify(gameRunnerService).runUntilFinished(1000, 100);
    }

    @Test
    void runsGameWithDefaultValuesWhenRequestBodyIsMissing() throws Exception {
        GameState finalState = new GameState(
                "game123",
                2,
                400,
                1,
                1050,
                1050,
                20
        );

        GameRunResult runResult = new GameRunResult(
                "target_reached",
                18,
                finalState,
                List.of()
        );

        when(gameRunnerService.runUntilFinished(1000, 100)).thenReturn(runResult);

        mockMvc.perform(post("/api/game/run"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status", is("target_reached")))
                .andExpect(jsonPath("$.data.steps", is(18)))
                .andExpect(jsonPath("$.data.finalState.score", is(1050)));

        verify(gameRunnerService).runUntilFinished(1000, 100);
    }

    @Test
    void rejectsInvalidRunRequestValues() throws Exception {
        mockMvc.perform(post("/api/game/run")
                        .contentType("application/json")
                        .content("""
                            {
                              "targetScore": 0,
                              "maxSteps": 501
                            }
                            """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code", is("VALIDATION_ERROR")));
    }

    @Test
    void allowsCorsPreflightFromLocalViteFrontend() throws Exception {
        mockMvc.perform(options("/api/game/start")
                        .header("Origin", "http://localhost:5173")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"));
    }
}
