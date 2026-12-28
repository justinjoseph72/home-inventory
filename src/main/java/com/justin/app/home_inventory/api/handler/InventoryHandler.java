package com.justin.app.home_inventory.api.handler;

import java.util.List;

import com.justin.app.home_inventory.api.model.CategoryResponse;
import com.justin.app.home_inventory.api.model.CreateCategory;
import com.justin.app.home_inventory.api.model.CreateItemRequest;
import com.justin.app.home_inventory.api.model.CreateItemResponse;
import com.justin.app.home_inventory.api.model.InventoryCategoryResponse;
import com.justin.app.home_inventory.domain.PersistedItem;

public interface InventoryHandler {

    CreateItemResponse saveNewItem(CreateItemRequest request);

    InventoryCategoryResponse fetchAllCategories();

    CategoryResponse createCategory(CreateCategory createCategory);

    CategoryResponse fetchCategoryById(String id);

    List<PersistedItem> findAllItemsForCategory(String categoryId);
}
