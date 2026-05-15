package com.mugloar.dragontrainer.service.strategy;

import com.mugloar.dragontrainer.dto.GameState;
import com.mugloar.dragontrainer.dto.ShopItem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class ItemPurchaseStrategyTest {

    private ItemPurchaseStrategy strategy;

    @BeforeEach
    void setUp() {
        strategy = new ItemPurchaseStrategy();
    }

    @Test
    void buysHealingPotionWhenOnlyOneLifeRemainsAndGoldIsEnough() {
        GameState state = gameState(1, 50);

        ShopItem healingPotion = new ShopItem(
                "hpot",
                "Healing potion",
                50
        );

        Optional<ShopItem> selected = strategy.selectItemToBuy(
                List.of(healingPotion),
                state
        );

        assertTrue(selected.isPresent());
        assertEquals("hpot", selected.get().id());
    }

    @Test
    void doesNotBuyHealingPotionWhenGoldIsInsufficient() {
        GameState state = gameState(1, 30);

        ShopItem healingPotion = new ShopItem(
                "hpot",
                "Healing potion",
                50
        );

        Optional<ShopItem> selected = strategy.selectItemToBuy(
                List.of(healingPotion),
                state
        );

        assertTrue(selected.isEmpty());
    }

    @Test
    void buysHealingPotionAtTwoLivesOnlyWhenGoldBufferIsEnough() {
        GameState state = gameState(2, 150);

        ShopItem healingPotion = new ShopItem(
                "hpot",
                "Healing potion",
                50
        );

        Optional<ShopItem> selected = strategy.selectItemToBuy(
                List.of(healingPotion),
                state
        );

        assertTrue(selected.isPresent());
        assertEquals("hpot", selected.get().id());
    }

    @Test
    void buysHealingPotionAtTwoLivesWhenAffordable() {
        GameState state = gameState(2, 100);

        ShopItem healingPotion = new ShopItem(
                "hpot",
                "Healing potion",
                50
        );

        Optional<ShopItem> selected = strategy.selectItemToBuy(
                List.of(healingPotion),
                state
        );

        assertTrue(selected.isPresent());
        assertEquals("hpot", selected.get().id());
    }

    @Test
    void doesNotBuyAnythingWhenLivesAreSafe() {
        GameState state = gameState(3, 500);

        ShopItem healingPotion = new ShopItem(
                "hpot",
                "Healing potion",
                50
        );

        Optional<ShopItem> selected = strategy.selectItemToBuy(
                List.of(healingPotion),
                state
        );

        assertTrue(selected.isEmpty());
    }

    @Test
    void ignoresUnknownItems() {
        GameState state = gameState(1, 500);

        ShopItem unknownItem = new ShopItem(
                "cs",
                "Claw Sharpening",
                100
        );

        Optional<ShopItem> selected = strategy.selectItemToBuy(
                List.of(unknownItem),
                state
        );

        assertTrue(selected.isEmpty());
    }

    private GameState gameState(int lives, int gold) {
        return new GameState(
                "game123",
                lives,
                gold,
                0,
                0,
                0,
                0
        );
    }
}
