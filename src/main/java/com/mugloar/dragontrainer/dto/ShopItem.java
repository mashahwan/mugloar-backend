package com.mugloar.dragontrainer.dto;

import java.util.Objects;

public record ShopItem(
        String id,
        String name,
        Integer cost
) {
    public ShopItem {
        Objects.requireNonNull(id, "id is required");
        Objects.requireNonNull(name, "name is required");
        Objects.requireNonNull(cost, "cost is required");
    }
}
