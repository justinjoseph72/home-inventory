package com.justin.app.home_inventory.api.model;

import java.util.List;

import lombok.Builder;

@Builder
public record SearchResponse(String requestId, String searchType, List<ItemResponse> items, String searchedAt) {
}
