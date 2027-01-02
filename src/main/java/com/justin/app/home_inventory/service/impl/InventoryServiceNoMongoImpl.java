package com.justin.app.home_inventory.service.impl;

import java.util.List;

import com.justin.app.home_inventory.domain.NewItem;
import com.justin.app.home_inventory.domain.PersistedItem;
import com.justin.app.home_inventory.service.InventoryService;
import org.jspecify.annotations.NonNull;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(name = "spring.mongodb.enabled", havingValue = "false")
public class InventoryServiceNoMongoImpl implements InventoryService {

    @Override
    public PersistedItem createNewItem(NewItem newItem) {
        return null;
    }

    @Override
    public List<PersistedItem> findItemsForCategoryId(@NonNull String categoryId) {
        return List.of();
    }
}
