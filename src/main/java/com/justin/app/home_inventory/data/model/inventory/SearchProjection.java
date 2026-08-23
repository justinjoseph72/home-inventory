package com.justin.app.home_inventory.data.model.inventory;

import java.time.LocalDateTime;

public record SearchProjection(String id, String name, double quantity, String unit, LocalDateTime createdAt) {
}
