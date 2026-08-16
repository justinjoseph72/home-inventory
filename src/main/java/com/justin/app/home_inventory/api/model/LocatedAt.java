package com.justin.app.home_inventory.api.model;

import lombok.Builder;

@Builder
public record LocatedAt(String area, String place) {
}
