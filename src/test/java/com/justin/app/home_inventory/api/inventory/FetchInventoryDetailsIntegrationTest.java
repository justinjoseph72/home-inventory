package com.justin.app.home_inventory.api.inventory;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import com.justin.app.home_inventory.config.ContainerConfig;
import com.justin.app.home_inventory.data.model.inventory.SearchProjection;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import tools.jackson.databind.JsonNode;

@SpringBootTest
@AutoConfigureMockMvc
@Import(ContainerConfig.class)
public class FetchInventoryDetailsIntegrationTest extends BaseComponentTest {

    @Test
    void verifySearchStockByPlaceLocationReturnsResponse() throws Exception {
        String snacksCatId = createCategory("snacks", "something");
        String cleaningCatId = createCategory("cleaning_items", "something");



        final String cashewPayload = REQUEST_BODY.replace("Sample Item", "Cashew nuts")
                .replace("10.0", "1.0")
                .replace("pieces", "box")
                .replace("food", "snacks")
                .replace("categoryId", snacksCatId)
                .replace("pantry", "store room");
        final String fabricSoftenerPayload = REQUEST_BODY.replace("Sample Item", "Fabric Softener")
                .replace("10.0", "2.0")
                .replace("pieces", "bottles")
                .replace("food", "cleaning")
                .replace("categoryId", cleaningCatId)
                .replace("kitchen", "upstairs")
                .replace("pantry", "store room");


        List.of(cashewPayload, fabricSoftenerPayload)
                .parallelStream()
                .forEach(payload -> {
                    String responseBody;
                    try {
                        responseBody = mockMvc.perform(MockMvcRequestBuilders.post("/v1/inventory/item")
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content(payload))
                                .andExpect(MockMvcResultMatchers.status().isCreated())
                                .andExpect(MockMvcResultMatchers.jsonPath("$.id", Matchers.notNullValue()))
                                .andExpect(MockMvcResultMatchers.jsonPath("$.createdAt", Matchers.notNullValue()))
                                .andReturn()
                                .getResponse()
                                .getContentAsString();
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }

                    JsonNode json = objectMapper.readTree(responseBody);
                    String id = json.get("id").asString();
                    String createdAt = json.get("createdAt").asString();

                    assertThat(id).isNotBlank();
                    assertThat(createdAt).isNotBlank();
                    assertThat(costcoListRepository.findById(id)).isPresent();
                });
        final List<SearchProjection> kitchen = inventoryRepository.findItemsByLocationRoom("kitchen");
        System.out.println(kitchen);

        //TODO implement the controller and response objects etc

        String searchPayload = """
                {
                    "locationName": "kitchen"
                }
                """;

        mockMvc.perform(MockMvcRequestBuilders.post("/v1/inventory/search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(searchPayload)
                )
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$[0].id", Matchers.notNullValue()))
                .andExpect(MockMvcResultMatchers.jsonPath("$[0].name", Matchers.notNullValue()))
                .andExpect(MockMvcResultMatchers.jsonPath("$[0].quantity", Matchers.notNullValue()));

    }
}
