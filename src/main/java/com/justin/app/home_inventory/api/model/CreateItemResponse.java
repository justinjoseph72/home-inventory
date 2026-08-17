package com.justin.app.home_inventory.api.model;

import lombok.Builder;

@Builder
public record CreateItemResponse(String id, String  name, String description, CategoryResponse category, double quantity, String unit, LocatedAt locatedAt, String createdAt) {


}
