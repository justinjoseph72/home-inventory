package com.justin.app.home_inventory.api.model;

import lombok.Builder;

@Builder
public record CategoryResponse(String id, String name, String description) {
}
