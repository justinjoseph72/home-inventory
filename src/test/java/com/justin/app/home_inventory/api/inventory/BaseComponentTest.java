package com.justin.app.home_inventory.api.inventory;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Arrays;

import com.justin.app.home_inventory.config.ContainerConfig;
import com.justin.app.home_inventory.data.model.inventory.CostcoListRepository;
import com.justin.app.home_inventory.data.model.inventory.InventoryRepository;
import org.hamcrest.Matchers;
import org.jspecify.annotations.NonNull;
import org.junit.jupiter.api.Assertions;
import org.opentest4j.AssertionFailedError;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
@Import(ContainerConfig.class)
class BaseComponentTest {

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected ObjectMapper objectMapper;

    @Autowired
    protected CostcoListRepository costcoListRepository;

    @Autowired
    protected InventoryRepository inventoryRepository;

    protected static final String REQUEST_BODY = """
            {
                "item": {
                    "name": "Sample Item",
                    "description": "This is a sample item used for demonstration purposes.",
                    "quantity": 10.0,
                    "unit": "pieces",
                    "category": "categoryId",
                    "locatedAt": {
                        "area": "kitchen",
                        "place": "pantry"
                    }
                }
            }
            """;

    protected String createCategory(String name, String description) {
        String payloadTemplate = """
                {
                 "name": "%s",
                 "description": "%s"
                }
                """.formatted(name, description);
        try {
            var firstRequestLocation = mockMvc.perform(MockMvcRequestBuilders.post("/v1/inventory/categories")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(payloadTemplate))
                    .andExpect(MockMvcResultMatchers.status().isCreated())
                    .andExpect(MockMvcResultMatchers.header().string("Location", Matchers.notNullValue()))
                    .andReturn()
                    .getResponse()
                    .getHeader( "Location");
            Assertions.assertNotNull(firstRequestLocation);
            return Arrays.asList(firstRequestLocation.split("/")).getLast();
        } catch (Exception e) {
            throw new AssertionFailedError("unable to create a category for %s ".formatted(name), e);
        }
    }

    protected @NonNull String getItemIdAfterCreateNewItem(@NonNull String payload) {
        try {
            var responseBody = mockMvc.perform(MockMvcRequestBuilders.post("/v1/inventory/item")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(payload))
                    .andExpect(MockMvcResultMatchers.status().isCreated())
                    .andExpect(MockMvcResultMatchers.jsonPath("$.id", Matchers.notNullValue()))
                    .andExpect(MockMvcResultMatchers.jsonPath("$.createdAt", Matchers.notNullValue()))
                    .andReturn()
                    .getResponse()
                    .getContentAsString();
            JsonNode json = objectMapper.readTree(responseBody);
            String id = json.get("id").asString();
            String createdAt = json.get("createdAt").asString();

            assertThat(id).isNotBlank();
            assertThat(createdAt).isNotBlank();
            return id;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }
}
