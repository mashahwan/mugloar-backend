package com.mugloar.dragontrainer.service.state;

import com.mugloar.dragontrainer.dto.GameState;
import com.mugloar.dragontrainer.exception.GameStateException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryGameStateStoreTest {
    private InMemoryGameStateStore store;

    @BeforeEach
    void setUp() {
        store = new InMemoryGameStateStore();
    }

    @Test
    void startsWithoutActiveGame() {
        assertFalse(store.hasActiveGame());
        assertEquals(Optional.empty(), store.find());
    }

    @Test
    void savesAndFindsGameState() {
        GameState state = createGameState();

        store.save(state);

        assertTrue(store.hasActiveGame());
        assertEquals(Optional.of(state), store.find());
    }

    @Test
    void getsRequiredGameStateWhenAvailable() {
        GameState state = createGameState();

        store.save(state);

        GameState result = store.getRequired();
        assertEquals(state, result);
    }

    @Test
    void throwsExceptionWhenRequiredGameStateIsMissing() {
        GameStateException exception = assertThrows(GameStateException.class, () -> store.getRequired());

        assertEquals("No active game. Start a game first.", exception.getMessage());
    }

    @Test
    void clearsGameState() {
        store.save(createGameState());

        store.clear();

        assertFalse(store.hasActiveGame());
        assertEquals(Optional.empty(), store.find());
    }

    @Test
    void replacesExistingGameState() {
        GameState first = new GameState(
                "game123",
                3,
                0,
                0,
                0,
                0,
                0
        );

        GameState second = new GameState(
                "game456",
                2,
                50,
                1,
                150,
                150,
                3
        );

        store.save(first);
        store.save(second);

        assertEquals(Optional.of(second), store.find());
        assertEquals("game456", store.getRequired().gameId());
    }

    private GameState createGameState() {
        return new GameState(
                "game123",
                3,
                0,
                0,
                0,
                0,
                0
        );
    }
}
