package com.justin.app.home_inventory.api.model;

public record CategorySearchRequest(String requestId, CategorySearchPayload category) implements SearchRequest {

    @Override
    public SearchType searchType() {
        return SearchType.CATEGORY;
    }
}
