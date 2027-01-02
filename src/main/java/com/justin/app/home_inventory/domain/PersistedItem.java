package com.justin.app.home_inventory.domain;

import java.time.LocalDateTime;

import com.justin.app.home_inventory.data.model.inventory.CostcoItem;
import com.justin.app.home_inventory.data.model.inventory.ItemCategory;
import com.justin.app.home_inventory.data.model.inventory.ItemIdentifier;
import lombok.Builder;

@Builder
public record PersistedItem(String id, String name, String description, Category category, Stock stock, Location location, LocalDateTime createdAt)
        implements Item {

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getDescription() {
        return description;
    }

    @Override
    public Stock getStock() {
        return stock;
    }

    @Override
    public Location getLocation() {
        return location;
    }

    @Override
    public String getCategoryId() {
        return category.id();
    }

    public CostcoItem toCostcoItem() {
        return CostcoItem.builder()
                .id(id)
                .createdAt(createdAt())
                .item(new ItemIdentifier(name, description, ItemCategory.builder().id(category.id()).build()))
                .stock(new com.justin.app.home_inventory.data.model.inventory.Stock(stock.quantity(), stock.unit()))
                .location(new com.justin.app.home_inventory.data.model.inventory.Location(location.room(), location().section()))
                .build();
    }
}
