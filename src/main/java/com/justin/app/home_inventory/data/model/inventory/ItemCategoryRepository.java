package com.justin.app.home_inventory.data.model.inventory;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
@ConditionalOnProperty(name = "spring.mongodb.enabled", havingValue = "true")
public interface ItemCategoryRepository extends MongoRepository<ItemCategory, String> {
}
