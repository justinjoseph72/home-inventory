package com.justin.app.home_inventory.data.model.inventory;

import org.springframework.data.mongodb.core.mapping.DocumentReference;

public record ItemIdentifier(String itemName, String description, @DocumentReference ItemCategory category) {
}
