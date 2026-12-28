package com.justin.app.home_inventory.api.inventory;

import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Arrays;

import com.justin.app.home_inventory.config.ContainerConfig;
import com.justin.app.home_inventory.data.model.inventory.CostcoListRepository;
import com.justin.app.home_inventory.data.model.inventory.InventoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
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

    protected String createCategory(String name, String description) throws Exception {
        String payloadTemplate = """
                {
                 "name": "%s",
                 "description": "%s"
                }
                """.formatted(name, description);
        final String firstRequestLocation = mockMvc.perform(post("/v1/inventory/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payloadTemplate))
                .andExpect(status().isCreated())
                .andExpect(MockMvcResultMatchers.header().string("Location", notNullValue()))
                .andReturn()
                .getResponse()
                .getHeader("Location");

        return Arrays.asList(firstRequestLocation.split("/")).getLast();
    }
}
