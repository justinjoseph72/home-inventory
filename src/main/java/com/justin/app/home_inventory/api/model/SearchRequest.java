package com.justin.app.home_inventory.api.model;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "searchType")
@JsonSubTypes({
        @JsonSubTypes.Type(value = CategorySearchRequest.class, name = SearchType.Name.CATEGORY),
        @JsonSubTypes.Type(value = LocationSearchRequest.class, name = SearchType.Name.LOCATION)
})
public sealed interface SearchRequest permits CategorySearchRequest, LocationSearchRequest {

    String requestId();

    SearchType searchType();
}
