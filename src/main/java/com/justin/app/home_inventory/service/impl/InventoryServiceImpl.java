package com.justin.app.home_inventory.service.impl;

import java.util.List;

import com.justin.app.home_inventory.data.model.inventory.CostcoItem;
import com.justin.app.home_inventory.data.model.inventory.CostcoListRepository;
import com.justin.app.home_inventory.data.model.inventory.ItemCategory;
import com.justin.app.home_inventory.data.model.inventory.ItemIdentifier;
import com.justin.app.home_inventory.domain.Category;
import com.justin.app.home_inventory.domain.Location;
import com.justin.app.home_inventory.domain.NewItem;
import com.justin.app.home_inventory.domain.PersistedItem;
import com.justin.app.home_inventory.domain.Stock;
import com.justin.app.home_inventory.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(name = "spring.mongodb.enabled", havingValue = "true")
public class InventoryServiceImpl implements InventoryService {

    //TODO add retry for TransientDataAccessException, DataAccessResourceFailureException DataAccessException exceptions and do retry logic
    @Autowired
    private CostcoListRepository costcoListRepository;



    @Override
    public PersistedItem createNewItem(NewItem newItem) {
        final PersistedItem persistedItem = newItem.toPersistedItem();
        costcoListRepository.save(persistedItem.toCostcoItem());
        return persistedItem;
    }

    @Override
    public List<PersistedItem> findItemsForCategoryId(@NonNull String categoryId) {
        final List<CostcoItem> allByCategoryId = costcoListRepository.findAllByCategoryId(categoryId);

        return allByCategoryId.stream()
                .map(item -> {
                    final ItemIdentifier itemIdentifier = item.getItem();
                    final ItemCategory category = itemIdentifier.category();
                    final com.justin.app.home_inventory.data.model.inventory.Location location = item.getLocation();
                    return PersistedItem.builder()
                            .id(item.getId())
                            .createdAt(item.getCreatedAt())
                            .category(Category.builder()
                                    .id(category.getId())
                                    .description(category.getDescription())
                                    .name(category.getName())
                                    .build())
                            .description(itemIdentifier.description())
                            .name(itemIdentifier.itemName())
                            .location(Location.builder()
                                    .room(location.room())
                                    .section(location.place())
                                    .build())
                            .stock(Stock.builder()
                                    .quantity(item.getStock().quantity())
                                    .unit(item.getStock().unit())
                                    .build())
                            .build();
                })
                .toList();
    }



}
