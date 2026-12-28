package com.justin.app.home_inventory.api;

import com.justin.app.home_inventory.api.handler.InventoryHandler;
import com.justin.app.home_inventory.api.model.CategorySearchPayload;
import com.justin.app.home_inventory.api.model.CategorySearchRequest;
import com.justin.app.home_inventory.api.model.LocationSearchRequest;
import com.justin.app.home_inventory.api.model.SearchRequest;
import com.justin.app.home_inventory.api.model.SearchResponse;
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

    @PostMapping(path = "/search", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<SearchResponse> performSearchInventory(@Valid @RequestBody SearchRequest searchRequest) {
        log.info("Received a request to search with type '{}' and request id '{}'", searchRequest.requestId(), searchRequest.searchType().name());
        switch (searchRequest) {
            case CategorySearchRequest(_, CategorySearchPayload(String categoryId)) -> {
                log.info("starting search for items for category id '{}'", categoryId);
                inventoryHandler.findAllItemsForCategory(categoryId);
            }
            case LocationSearchRequest locationSearchRequest -> {
                return new ResponseEntity<>(HttpStatus.NOT_IMPLEMENTED);
            }
        }
        return new ResponseEntity<>(HttpStatus.NOT_IMPLEMENTED);

    }
}
