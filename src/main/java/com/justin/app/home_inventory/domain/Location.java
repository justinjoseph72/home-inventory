package com.justin.app.home_inventory.domain;

import lombok.Builder;

@Builder
public record Location(String room, String section) {
}
