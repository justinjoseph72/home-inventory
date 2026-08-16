package com.justin.app.home_inventory.domain;

import lombok.Builder;

@Builder
public record Category(String id, String name, String description) {
}
