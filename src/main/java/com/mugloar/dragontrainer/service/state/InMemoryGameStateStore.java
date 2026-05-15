package com.mugloar.dragontrainer.service.state;

import com.mugloar.dragontrainer.dto.GameState;
import com.mugloar.dragontrainer.exception.GameStateException;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

@Service
public class InMemoryGameStateStore implements GameStateStore {
    private AtomicReference<GameState> currentGameState = new AtomicReference<>();

    @Override
    public void save(GameState gameState) {
        currentGameState.set(gameState);
    }

    @Override
    public Optional<GameState> find() {
        return Optional.ofNullable(currentGameState.get());
    }

    @Override
    public GameState getRequired() {
        return find().orElseThrow(() ->
                new GameStateException("No active game. Start a game first.")
        );
    }

    @Override
    public void clear() {
        currentGameState.set(null);
    }

    @Override
    public boolean hasActiveGame() {
        return currentGameState.get() != null;
    }
}
