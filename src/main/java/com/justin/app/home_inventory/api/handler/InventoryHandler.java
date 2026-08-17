package com.justin.app.home_inventory.api.handler;

import com.justin.app.home_inventory.api.model.CategoryResponse;
import com.justin.app.home_inventory.api.model.CreateCategory;
import com.justin.app.home_inventory.api.model.CreateItemRequest;
import com.justin.app.home_inventory.api.model.CreateItemResponse;
import com.justin.app.home_inventory.api.model.InventoryCategoryResponse;

public interface InventoryHandler {

    CreateItemResponse saveNewItem(CreateItemRequest request);

    InventoryCategoryResponse fetchAllCategories();

    CategoryResponse createCategory(CreateCategory createCategory);

    CategoryResponse fetchCategoryById(String id);
}
