package com.justin.app.home_inventory.api.model;

public record LocationSearchRequest(String requestId, LocationSearchPayload location)  implements SearchRequest{

    @Override
    public SearchType searchType() {
        return SearchType.LOCATION;
    }
}
