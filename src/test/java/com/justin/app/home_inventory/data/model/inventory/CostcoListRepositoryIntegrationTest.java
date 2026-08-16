package com.justin.app.home_inventory.data.model.inventory;

import static org.assertj.core.api.Assertions.assertThat;

import com.justin.app.home_inventory.config.ContainerConfig;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.mongodb.test.autoconfigure.DataMongoTest;
import org.springframework.context.annotation.Import;

@DataMongoTest
@Import(ContainerConfig.class)
class CostcoListRepositoryIntegrationTest {

    @Autowired
    private CostcoListRepository costcoListRepository;

    @Autowired
    private ItemCategoryRepository itemCategoryRepository;

    @Test
    void savesAndRetrievesCostcoItemFromMongoContainer() {
        ItemCategory category = itemCategoryRepository.save(ItemCategory.builder()
                .id(UUID.randomUUID().toString())
                .name("Household")
                .description("Household items")
                .build());

        CostcoItem item = CostcoItem.builder()
                .item(new ItemIdentifier("Paper Towels", "Household paper towels", category))
                .location(new Location("Garage", "Shelf"))
                .stock(new Stock(2, "pack"))
                .createdAt(LocalDateTime.now())
                .build();

        CostcoItem saved = costcoListRepository.save(item);

        Optional<CostcoItem> found = costcoListRepository.findById(saved.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getItem().itemName()).isEqualTo("Paper Towels");
        assertThat(found.get().getLocation().room()).isEqualTo("Garage");
        assertThat(found.get().getItem().category()).isNotNull();
        assertThat(found.get().getItem().category().getName()).isEqualTo("Household");
    }
}
