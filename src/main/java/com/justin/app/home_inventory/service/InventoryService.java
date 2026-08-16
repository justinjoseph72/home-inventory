package com.justin.app.home_inventory.service;

import com.justin.app.home_inventory.domain.NewItem;
import com.justin.app.home_inventory.domain.PersistedItem;

public interface InventoryService {

    PersistedItem createNewItem(NewItem newItem);

}
