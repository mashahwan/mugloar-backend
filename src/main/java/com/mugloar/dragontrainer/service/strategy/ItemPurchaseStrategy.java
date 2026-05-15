package com.mugloar.dragontrainer.service.strategy;

import com.mugloar.dragontrainer.dto.GameState;
import com.mugloar.dragontrainer.dto.ShopItem;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
public class ItemPurchaseStrategy {

    private static final String HEALING_POTION_ID = "hpot";

    public Optional<ShopItem> selectItemToBuy(List<ShopItem> shopItems, GameState currentState) {
        if (!shouldBuyHealingPotion(currentState)) {
            return Optional.empty();
        }

        return shopItems.stream()
                .filter(this::isHealingPotion)
                .filter(item -> currentState.gold() >= item.cost())
                .min(Comparator.comparingInt(ShopItem::cost));
    }

    private boolean shouldBuyHealingPotion(GameState currentState) {
        return currentState.lives() <= 2;
    }

    private boolean isHealingPotion(ShopItem item) {
        return HEALING_POTION_ID.equals(item.id());
    }
}
