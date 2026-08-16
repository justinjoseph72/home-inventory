package com.justin.app.home_inventory.api.model;

import lombok.Builder;

@Builder
public record CreateItemRequest(ItemPayload item) {

    @Builder
    public record ItemPayload(String name, String description, String category, double quantity, String unit, LocatedAt locatedAt) {
    }
}
