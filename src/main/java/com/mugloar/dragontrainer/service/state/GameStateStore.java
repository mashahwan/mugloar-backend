package com.mugloar.dragontrainer.service.state;

import com.mugloar.dragontrainer.dto.GameState;

import java.util.Optional;

public interface GameStateStore {
    void save(GameState gameState);

    Optional<GameState> find();

    GameState getRequired();

    void clear();

    boolean hasActiveGame();
}
