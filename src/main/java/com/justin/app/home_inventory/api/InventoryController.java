package com.justin.app.home_inventory.api;

import java.net.URI;

import com.justin.app.home_inventory.api.handler.InventoryHandler;
import com.justin.app.home_inventory.api.model.CategoryResponse;
import com.justin.app.home_inventory.api.model.CreateCategory;
import com.justin.app.home_inventory.api.model.CreateItemRequest;
import com.justin.app.home_inventory.api.model.CreateItemResponse;
import com.justin.app.home_inventory.api.model.InventoryCategoryResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController()
@RequestMapping(path = "/v1/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryHandler inventoryHandler;

    @PostMapping(path = "/item", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CreateItemResponse> createNewItem(@RequestBody CreateItemRequest request) {
        CreateItemResponse response = inventoryHandler.saveNewItem(request);
        URI location = ServletUriComponentsBuilder
                .fromCurrentContextPath()
                .path("/items/{id}")
                .buildAndExpand(response.id())
                .toUri();
        return ResponseEntity.created(location).body(response);
    }

    @PostMapping(path = "/categories",  consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CategoryResponse> createNewCategory(@RequestBody CreateCategory createCategory) {
        CategoryResponse categoryResponse = inventoryHandler.createCategory(createCategory);
        URI location = ServletUriComponentsBuilder
                .fromCurrentContextPath()
                .path("/categories/{id}")
                .buildAndExpand(categoryResponse.id())
                .toUri();
        return ResponseEntity.created(location).body(categoryResponse);
    }

    @GetMapping(path = "/categories",  produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<InventoryCategoryResponse> getAllAvailableCategories() {
        InventoryCategoryResponse response = inventoryHandler.fetchAllCategories();
        return ResponseEntity.ok(response);
    }

    @GetMapping(path = "/categories/{id}",  produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CategoryResponse> getCategoryYdId(@PathVariable String id) {
        CategoryResponse response = inventoryHandler.fetchCategoryById(id);
        return ResponseEntity.ok(response);
    }
}
