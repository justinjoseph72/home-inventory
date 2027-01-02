package com.justin.app.home_inventory.api;

import java.util.List;

import com.justin.app.home_inventory.api.handler.InventoryHandler;
import com.justin.app.home_inventory.api.mappers.ApiModelMappers;
import com.justin.app.home_inventory.api.model.CategorySearchPayload;
import com.justin.app.home_inventory.api.model.CategorySearchRequest;
import com.justin.app.home_inventory.api.model.LocationSearchRequest;
import com.justin.app.home_inventory.api.model.SearchRequest;
import com.justin.app.home_inventory.api.model.SearchResponse;
import com.justin.app.home_inventory.domain.PersistedItem;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/v1/inventory")
@RequiredArgsConstructor
@Slf4j
public class InventorySearchController {

    private final InventoryHandler inventoryHandler;

    private final ApiModelMappers mappers;

    @PostMapping(path = "/search", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<SearchResponse> performSearchInventory(@Valid @RequestBody SearchRequest searchRequest) {
        log.info("Received a request to search with type '{}' and request id '{}'", searchRequest.requestId(), searchRequest.searchType().name());
        return switch (searchRequest) {
            case CategorySearchRequest(_, CategorySearchPayload(String categoryId)) -> {
                log.info("starting search for items for category id '{}'", categoryId);
                final List<PersistedItem> allItemsForCategory = inventoryHandler.findAllItemsForCategory(categoryId);
                log.info("found '{}' items for category id '{}' with request id '{}'", allItemsForCategory.size(), categoryId, searchRequest.requestId());
                final SearchResponse searchResponse = mappers.buildSearchResponse(searchRequest, allItemsForCategory);
                yield ResponseEntity.ok(searchResponse);

            }
            case LocationSearchRequest locationSearchRequest -> {
                log.warn("the request for search by location is not implemented yet");
                yield new ResponseEntity<>(HttpStatus.NOT_IMPLEMENTED);
            }
        };

    }
}
