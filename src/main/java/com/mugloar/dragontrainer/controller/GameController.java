package com.mugloar.dragontrainer.controller;

import com.mugloar.dragontrainer.dto.Ad;
import com.mugloar.dragontrainer.dto.BuyItemRequest;
import com.mugloar.dragontrainer.dto.BuyResult;
import com.mugloar.dragontrainer.dto.GameRunRequest;
import com.mugloar.dragontrainer.dto.GameRunResult;
import com.mugloar.dragontrainer.dto.GameState;
import com.mugloar.dragontrainer.dto.GameStepResult;
import com.mugloar.dragontrainer.dto.Reputation;
import com.mugloar.dragontrainer.dto.ShopItem;
import com.mugloar.dragontrainer.dto.SolveAdRequest;
import com.mugloar.dragontrainer.dto.SolveResult;
import com.mugloar.dragontrainer.service.GameRunnerService;
import com.mugloar.dragontrainer.service.MugloarApiClient;
import com.mugloar.dragontrainer.service.state.GameStateStore;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import jakarta.validation.Valid;

import java.util.List;
import java.util.Map;

@RestController
public class GameController {
    private final MugloarApiClient mugloarApiClient;
    private final GameStateStore gameStateStore;
    private final GameRunnerService gameRunnerService;

    public GameController(
            MugloarApiClient mugloarApiClient,
            GameStateStore gameStateStore,
            GameRunnerService gameRunnerService
    ) {
        this.mugloarApiClient = mugloarApiClient;
        this.gameStateStore = gameStateStore;
        this.gameRunnerService = gameRunnerService;
    }

    @PostMapping("/api/game/start")
    public ResponseEntity<Map<String, GameState>> startGame() {
        GameState gameState = mugloarApiClient.startGame();

        gameStateStore.save(gameState);

        return ResponseEntity.ok(Map.of("data", gameState));
    }

    @GetMapping("/api/game/state")
    public ResponseEntity<Map<String, GameState>> getGameState() {
        GameState gameState = gameStateStore.getRequired();

        return ResponseEntity.ok(Map.of("data", gameState));
    }

    @GetMapping("/api/game/messages")
    public ResponseEntity<Map<String, List<Ad>>> getMessages() {
        GameState gameState = gameStateStore.getRequired();

        List<Ad> messages = mugloarApiClient.getMessages(gameState.gameId());

        return ResponseEntity.ok(Map.of("data", messages));
    }

    @GetMapping("/api/game/shop")
    public ResponseEntity<Map<String, List<ShopItem>>> getShopItems() {
        GameState gameState = gameStateStore.getRequired();

        List<ShopItem> shopItems = mugloarApiClient.getShopItems(gameState.gameId());

        return ResponseEntity.ok(Map.of("data", shopItems));
    }

    @PostMapping("/api/game/shop/buy")
    public ResponseEntity<Map<String, Object>> buyItem(@Valid @RequestBody BuyItemRequest request) {
        GameState currentState = gameStateStore.getRequired();

        BuyResult buyResult = mugloarApiClient.buyItem(currentState.gameId(), request.itemId());

        GameState updatedState = currentState.withBuyResult(buyResult);

        gameStateStore.save(updatedState);

        return ResponseEntity.ok(Map.of(
                "data", Map.of(
                        "purchase", buyResult,
                        "state", updatedState
                )
        ));
    }

    @GetMapping("/api/game/reputation")
    public ResponseEntity<Map<String, Reputation>> getReputation() {
        GameState gameState = gameStateStore.getRequired();

        Reputation reputation = mugloarApiClient.getReputation(gameState.gameId());

        return ResponseEntity.ok(Map.of("data", reputation));
    }

    @PostMapping("/api/game/messages/solve")
    public ResponseEntity<Map<String, Object>> solveAd(@Valid @RequestBody SolveAdRequest request) {
        GameState currentState = gameStateStore.getRequired();

        SolveResult solveResult = mugloarApiClient.solveMessage(currentState.gameId(), request.adId());

        GameState updatedState = currentState.withSolveResult(solveResult);

        gameStateStore.save(updatedState);

        return ResponseEntity.ok(Map.of(
                "data", Map.of(
                        "solve", solveResult,
                        "state", updatedState
                )
        ));
    }

    @PostMapping("/api/game/step")
    public ResponseEntity<Map<String, GameStepResult>> runSingleStep() {
        GameStepResult result = gameRunnerService.runSingleStep();

        return ResponseEntity.ok(Map.of("data", result));
    }

    @PostMapping("/api/game/run")
    public ResponseEntity<Map<String, GameRunResult>> runGame(
            @Valid @RequestBody(required = false) GameRunRequest request
    ) {
        GameRunRequest resolvedRequest = request != null
                ? request
                : new GameRunRequest(null, null);

        GameRunResult result = gameRunnerService.runUntilFinished(
                resolvedRequest.resolvedTargetScore(),
                resolvedRequest.resolvedMaxSteps()
        );

        return ResponseEntity.ok(Map.of("data", result));
    }
}
