package com.justin.app.home_inventory.service.impl;

import com.justin.app.home_inventory.data.model.inventory.CostcoListRepository;
import com.justin.app.home_inventory.domain.NewItem;
import com.justin.app.home_inventory.domain.PersistedItem;
import com.justin.app.home_inventory.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(name = "spring.mongodb.enabled", havingValue = "true")
public class InventoryServiceImpl implements InventoryService {

    @Autowired
    private CostcoListRepository costcoListRepository;



    @Override
    public PersistedItem createNewItem(NewItem newItem) {
        final PersistedItem persistedItem = newItem.toPersistedItem();
        costcoListRepository.save(persistedItem.toCostcoItem());
        return persistedItem;
    }



}
