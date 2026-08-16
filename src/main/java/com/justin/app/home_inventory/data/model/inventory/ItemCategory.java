package com.justin.app.home_inventory.data.model.inventory;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("item_category")
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Setter
public class ItemCategory {

    @Id
    private String id;

    private String name;
    private String description;
}
