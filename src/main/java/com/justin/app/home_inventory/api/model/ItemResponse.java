package com.justin.app.home_inventory.api.model;

import lombok.Builder;

@Builder
public record ItemResponse(String id, String categoryId, double quantity, String unit, LocatedAt locatedAt) {
}
