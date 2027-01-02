package com.justin.app.home_inventory.api.mappers;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

import com.justin.app.home_inventory.api.model.ItemResponse;
import com.justin.app.home_inventory.api.model.LocatedAt;
import com.justin.app.home_inventory.api.model.SearchRequest;
import com.justin.app.home_inventory.api.model.SearchResponse;
import com.justin.app.home_inventory.domain.PersistedItem;
import org.springframework.stereotype.Component;

@Component
public class ApiModelMappers {

    public SearchResponse buildSearchResponse(SearchRequest request, List<PersistedItem> persistedItems) {
        return SearchResponse.builder()
                .requestId(request.requestId())
                .searchType(request.searchType().name())
                .searchedAt(LocalDateTime.now(ZoneOffset.UTC).toString())
                .items(persistedItems.stream()
                        .map(this::mapToItem)
                .toList())
                .build();
    }

    private ItemResponse mapToItem(PersistedItem persistedItem) {
        return ItemResponse.builder()
                .id(persistedItem.id())
                .categoryId(persistedItem.getCategoryId())
                .locatedAt(LocatedAt.builder()
                        .area(persistedItem.getLocation().room())
                        .place(persistedItem.getLocation().section())
                        .build())
                .quantity(persistedItem.getStock().quantity())
                .unit(persistedItem.getStock().unit())
                .build();
    }
}
