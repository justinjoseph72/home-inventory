package com.justin.app.home_inventory.api.model;

import org.springframework.core.io.support.SpringFactoriesLoader;

public enum SearchType {

    LOCATION(Name.LOCATION),
    CATEGORY(Name.CATEGORY);

    private final String value;

    SearchType(String value) {
        this.value = value;
    }

    String getValue() {
        return value;
    }

    public static class Name {

        public static final String LOCATION = "LOCATION";
        public static final String CATEGORY = "CATEGORY";
    }
}
