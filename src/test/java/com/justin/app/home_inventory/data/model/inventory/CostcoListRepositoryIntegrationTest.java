package com.justin.app.home_inventory.data.model.inventory;

import static org.assertj.core.api.Assertions.assertThat;

import com.justin.app.home_inventory.config.ContainerConfig;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.mongodb.test.autoconfigure.DataMongoTest;
import org.springframework.context.annotation.Import;

@DataMongoTest
@Import(ContainerConfig.class)
class CostcoListRepositoryIntegrationTest {

    @Autowired
    private CostcoListRepository costcoListRepository;

    @Test
    void savesAndRetrievesCostcoItemFromMongoContainer() {
        CostcoItem item = CostcoItem.builder()
                .itemName("Paper Towels")
                .category("Household")
                .location("Garage")
                .quantity(2)
                .unit("pack")
                .createdAt(LocalDateTime.now())
                .build();

        CostcoItem saved = costcoListRepository.save(item);

        Optional<CostcoItem> found = costcoListRepository.findById(saved.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getItemName()).isEqualTo("Paper Towels");
        assertThat(found.get().getCategory()).isEqualTo("Household");
    }
}
