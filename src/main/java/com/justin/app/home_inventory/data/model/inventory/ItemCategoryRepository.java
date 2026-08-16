package com.justin.app.home_inventory.data.model.inventory;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface ItemCategoryRepository extends MongoRepository<ItemCategory, String> {
}
