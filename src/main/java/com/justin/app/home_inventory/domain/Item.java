package com.justin.app.home_inventory.domain;

public sealed interface Item permits NewItem, PersistedItem {

    String getName();

    String getCategory();

    String getDescription();

    Stock getStock();

    Location getLocation();
}
