package com.mugloar.dragontrainer.dto;

import jakarta.validation.constraints.NotBlank;

public record BuyItemRequest(
        @NotBlank(message = "itemId is required")
        String itemId
) {
}
