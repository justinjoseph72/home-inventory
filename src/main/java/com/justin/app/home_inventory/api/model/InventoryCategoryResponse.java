package com.justin.app.home_inventory.api.model;

import java.util.List;


import lombok.Builder;

@Builder
public record InventoryCategoryResponse(List<CategoryResponse> categories) {


    @Builder
    public record CategoryResponse(String id, String name, String description) {}
}
