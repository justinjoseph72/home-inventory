package com.justin.app.home_inventory.data.model.inventory;

import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

@RequiredArgsConstructor
@Repository
@ConditionalOnProperty(name = "spring.mongodb.enabled", havingValue = "true")
public class InventoryRepository {

    private final MongoTemplate mongoTemplate;

    public List<SearchProjection> findItemsByLocationRoom(String locationRoom) {
        Aggregation aggregation = Aggregation.newAggregation(
                        Aggregation.match(Criteria.where("location.room").is(locationRoom)),
                        Aggregation.project()
                                .and("_id").as("id")
                                .and("item.itemName").as("name")
                                .and("stock.quantity").as("quantity")
                                .and("stock.unit").as("unit")
                                .and("createdAt").as("createdAt"),
                        Aggregation.sort(Sort.by(
                                Sort.Order.desc("stock.quantity"),
                                Sort.Order.asc("createdAt")
                        ))
                )
                .withOptions(org.springframework.data.mongodb.core.aggregation.AggregationOptions.builder()
                        .comment("application: search by location name")
                        .build());
        return mongoTemplate.aggregate(aggregation,  "costco_list",SearchProjection.class).getMappedResults();
    }
}
