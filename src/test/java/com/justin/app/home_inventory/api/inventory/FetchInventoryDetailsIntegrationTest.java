package com.justin.app.home_inventory.api.inventory;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

import com.jayway.jsonpath.JsonPath;
import com.justin.app.home_inventory.config.ContainerConfig;
import com.justin.app.home_inventory.data.model.inventory.SearchProjection;
import org.hamcrest.Matchers;
import org.jspecify.annotations.NonNull;
import org.junit.jupiter.api.Assertions;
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

    @Test
    void searchingForCategoryShouldProvideLocationAndStockDetailsForAllItems() throws Exception {
        String snacksCatId = createCategory("snacks", "Snacks for kids and grownups");
        String cleaningCatId = createCategory("cleaning_items", "household cleaning items");

        final String cashewPayload = REQUEST_BODY.replace("Sample Item", "Cashew nuts")
                .replace("10.0", "1.0")
                .replace("pieces", "box")
                .replace("food", "snacks")
                .replace("categoryId", snacksCatId)
                .replace("pantry", "store room");
        final String mixedNutsPayload = REQUEST_BODY.replace("Sample Item", "Cashew nuts")
                .replace("10.0", "3.0")
                .replace("pieces", "box")
                .replace("food", "snacks")
                .replace("categoryId", snacksCatId)
                .replace("pantry", "store room");
        final String chocolateBarBoxPayload = REQUEST_BODY.replace("Sample Item", "Cashew nuts")
                .replace("10.0", "2.0")
                .replace("pieces", "box")
                .replace("food", "snacks")
                .replace("categoryId", snacksCatId)
                .replace("pantry", "store room");
        final String cantuciniPayload = REQUEST_BODY.replace("Sample Item", "Cashew nuts")
                .replace("10.0", "2.0")
                .replace("pieces", "bag")
                .replace("food", "snacks")
                .replace("categoryId", snacksCatId)
                .replace("pantry", "store room");

        final String fabricSoftenerPayload = REQUEST_BODY.replace("Sample Item", "Fabric Softener")
                .replace("10.0", "2.0")
                .replace("pieces", "bottles")
                .replace("food", "cleaning")
                .replace("categoryId", cleaningCatId)
                .replace("kitchen", "loft")
                .replace("pantry", "rack");

        final String dishwasherTabletsPayload = REQUEST_BODY.replace("Sample Item", "Fabric Softener")
                .replace("10.0", "2.0")
                .replace("pieces", "packs")
                .replace("food", "cleaning")
                .replace("categoryId", cleaningCatId)
                .replace("kitchen", "upstairs")
                .replace("pantry", "store room");

        final List<String> snacksIds = Stream.of(cashewPayload,mixedNutsPayload, chocolateBarBoxPayload, cantuciniPayload)
                .map(this::getItemIdAfterCreateNewItem)
                .toList();
        Assertions.assertEquals(4, snacksIds.size());
        final List<String> washingIds = Stream.of(fabricSoftenerPayload, dishwasherTabletsPayload)
                .map(this::getItemIdAfterCreateNewItem)
                .toList();
        Assertions.assertEquals(2, washingIds.size());

        String searchPayload = """
                {
                 "requestId": "replaceRequestIdUuid",
                 "searchType": "CATEGORY",
                 "category": {
                    "id": "replaceCategoryId"
                 }
                }
                """;

        String detailsResponse = """
                {
                  "requestId": "338216e2-de90-448e-a2b2-ce28126f9d86",
                  "items": [
                   {
                    "id": "81a7641c-850a-414f-b69f-c98d331b66cb",
                    "locatedAt":
                        {
                            "area":"kitchen",
                            "place":"store room"
                        },
                    "quantity":1.0,
                    "unit":"box",
                    "categoryId": "sdf"
                   },
                    {
                    "id": "e2d02b4d-bfe3-459a-b515-85ff81807d5d",
                    "locatedAt":
                        {
                            "area":"kitchen",
                            "place":"store room"
                        },
                    "quantity":1.0,
                    "unit":"box",
                    "categoryId": "sdf"
                   }
                  ]
                }
                """;

        //TODO implement the endpoint
        final String snacksCatSearchPayload =  searchPayload.replace("replaceRequestIdUuid", UUID.randomUUID().toString())
                .replace("replaceCategoryId", snacksCatId);

        final String payloadRequestId = JsonPath.parse(snacksCatSearchPayload).read("$.requestId", String.class);

        mockMvc.perform(MockMvcRequestBuilders.post("/v1/inventory/search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(snacksCatSearchPayload)
                )
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.requestId", Matchers.equalTo(payloadRequestId)))
                .andExpect(MockMvcResultMatchers.jsonPath("length($.items)", Matchers.equalTo(snacksIds.size())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.items[*].id", Matchers.containsInAnyOrder(snacksIds)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.items[*].categoryId", Matchers.everyItem(Matchers.equalTo(snacksCatId))))
                .andExpect(MockMvcResultMatchers.jsonPath("$.searchedAt", Matchers.notNullValue()));



    }


}
