package com.justin.app.home_inventory.data.model.inventory;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("costco_list")
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Setter
public class CostcoItem {

    @Id
    private String id;

    private String itemName;
    private String category;
    private String location;
    private double quantity;
    private String unit;
    private LocalDateTime createdAt;

}
