package com.justin.app.home_inventory.data.model.inventory;

import java.util.List;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
@ConditionalOnProperty(name = "spring.mongodb.enabled", havingValue = "true")
public interface CostcoListRepository extends MongoRepository<CostcoItem, String> {

    @Query("{ 'item.category.id': ?0}")
    List<CostcoItem> findAllByCategoryId(String categoryId);
}
