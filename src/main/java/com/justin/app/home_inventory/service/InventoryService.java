package com.justin.app.home_inventory.service;

import java.util.List;

import com.justin.app.home_inventory.domain.NewItem;
import com.justin.app.home_inventory.domain.PersistedItem;
import org.jspecify.annotations.NonNull;

public interface InventoryService {

    PersistedItem createNewItem(NewItem newItem);

    List<PersistedItem> findItemsForCategoryId(String categoryId);

}
