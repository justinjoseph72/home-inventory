package com.justin.app.home_inventory.api.model;

public record ItemResponse(String id, String categoryId, double quantity, String unit, LocatedAt locatedAt) {
}
