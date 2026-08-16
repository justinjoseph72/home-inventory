package com.justin.app.home_inventory.domain;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

import lombok.Builder;

@Builder
public record NewItem(String name, String description, String category, Stock stock, Location location) implements Item {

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
    public String getCategory() {
        return category;
    }

    @Override
    public Location getLocation() {
        return location;
    }

    public PersistedItem toPersistedItem() {
        return PersistedItem.builder()
                .id(UUID.randomUUID().toString())
                .createdAt(LocalDateTime.now(ZoneOffset.UTC))
                .description(description)
                .category(category)
                .name(name)
                .stock(stock)
                .location(location)
                .build();
    }
}
