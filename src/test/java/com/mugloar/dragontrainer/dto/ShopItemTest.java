package com.mugloar.dragontrainer.dto;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ShopItemTest {
    @Test
    void createShopItem() {
        ShopItem item = new ShopItem(
                "hpot",
                "Healing potion",
                50
        );

        assertEquals("hpot", item.id());
        assertEquals("Healing potion", item.name());
        assertEquals(50, item.cost());
    }

    @Test
    void rejectsMissingId() {
        NullPointerException exception = assertThrows(NullPointerException.class, () -> new ShopItem(
                null,
                "Healing potion",
                50
            )
        );

        assertEquals("id is required", exception.getMessage());
    }

    @Test
    void rejectsMissingName() {
        NullPointerException exception = assertThrows(NullPointerException.class, () -> new ShopItem(
                    "hpot",
                    null,
                    50
                )
        );

        assertEquals("name is required", exception.getMessage());
    }

    @Test
    void rejectsMissingCost() {
        NullPointerException exception = assertThrows(NullPointerException.class, () -> new ShopItem(
                    "hpot",
                    "Healing potion",
                    null
                )
        );

        assertEquals("cost is required", exception.getMessage());
    }
}
