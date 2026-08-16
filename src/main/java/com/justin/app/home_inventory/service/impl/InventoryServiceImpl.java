package com.justin.app.home_inventory.service.impl;

import com.justin.app.home_inventory.data.model.inventory.CostcoListRepository;
import com.justin.app.home_inventory.domain.NewItem;
import com.justin.app.home_inventory.domain.PersistedItem;
import com.justin.app.home_inventory.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class InventoryServiceImpl implements InventoryService {

    private final CostcoListRepository costcoListRepository;



    @Override
    public PersistedItem createNewItem(NewItem newItem) {
        final PersistedItem persistedItem = newItem.toPersistedItem();
        costcoListRepository.save(persistedItem.toCostcoItem());
        return persistedItem;
    }



}
