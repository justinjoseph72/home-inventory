package com.justin.app.home_inventory.service.errors;

import lombok.Getter;

@Getter
public class ResourceNotFoundException extends RuntimeException {

    private final String resourceName;
    private final String id;

    public ResourceNotFoundException(String name, String id) {
        this.resourceName = name;
        this.id = id;
        super("%s with id %s not found".formatted(name, id));

    }
}
