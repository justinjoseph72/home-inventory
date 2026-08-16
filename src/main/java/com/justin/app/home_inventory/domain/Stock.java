package com.justin.app.home_inventory.domain;

import lombok.Builder;

@Builder
public record Stock(double quantity, String unit) {

}
