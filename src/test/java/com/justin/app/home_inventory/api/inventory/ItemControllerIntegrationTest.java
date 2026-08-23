package com.justin.app.home_inventory.api.inventory;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import com.justin.app.home_inventory.config.ContainerConfig;
import com.justin.app.home_inventory.data.model.inventory.CostcoListRepository;
import com.justin.app.home_inventory.data.model.inventory.InventoryRepository;
import com.justin.app.home_inventory.data.model.inventory.SearchProjection;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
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
class ItemControllerIntegrationTest {

    private static final String REQUEST_BODY = """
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

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CostcoListRepository costcoListRepository;

    @Autowired
    private InventoryRepository inventoryRepository;

    @Test
    void createsItemAndMakesItFetchableById() throws Exception {

        String payload = """
                {
                 "name": "sample",
                 "description": "Sample category"
                }
                """;
        final String firstRequestLocation = mockMvc.perform(post("/v1/inventory/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(MockMvcResultMatchers.header().string("Location", notNullValue()))
                .andReturn()
                .getResponse()
                .getHeader("Location");

        final String categoryId = Arrays.asList(firstRequestLocation.split("/")).getLast();
        final String updatedPayload = REQUEST_BODY.replace("categoryId", categoryId);

        String responseBody = mockMvc.perform(post("/v1/inventory/item")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updatedPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.name").value("Sample Item"))
                .andExpect(jsonPath("$.description").value("This is a sample item used for demonstration purposes."))
                .andExpect(jsonPath("$.quantity").value(10.0))
                .andExpect(jsonPath("$.unit").value("pieces"))
                .andExpect(jsonPath("$.category.id").value(categoryId))
                .andExpect(jsonPath("$.category.name").value("sample"))
                .andExpect(jsonPath("$.category.description").value("Sample category"))
                .andExpect(jsonPath("$.locatedAt.area").value("kitchen"))
                .andExpect(jsonPath("$.locatedAt.place").value("pantry"))
                .andExpect(jsonPath("$.createdAt", notNullValue()))
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode json = objectMapper.readTree(responseBody);
        String id = json.get("id").asText();
        String createdAt = json.get("createdAt").asText();

        assertThat(id).isNotBlank();
        assertThat(createdAt).isNotBlank();
        assertThat(costcoListRepository.findById(id)).isPresent();
    }

    @Test
    void verifyConcurrentCategoryCreationShouldNotCreateDuplicateCategories() throws Exception {
        String payloadTemplate = """
                {
                 "name": "%s",
                 "description": "Sample category"
                }
                """;

        List<String> categories = List.of("one", "one", "two", "two", "three", "four", "three", "five");
        final List<String> payloads = categories.stream()
                .map(payloadTemplate::formatted)
                .toList();
        CountDownLatch latch = new CountDownLatch(payloads.size());
        Set<String> categoryIds = new HashSet<>();
        try(ExecutorService executorService = Executors.newVirtualThreadPerTaskExecutor()) {
            for (String payload : payloads) {

                executorService.execute(() -> {
                    latch.countDown();
                    try {
                        final String categoryLocation = mockMvc.perform(post("/v1/inventory/categories")
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content(payload))
                                .andExpect(status().isCreated())
                                .andExpect(MockMvcResultMatchers.header().string("Location", notNullValue()))
                                .andReturn()
                                .getResponse()
                                .getHeader("Location");

                        final String categoryId = Arrays.asList(categoryLocation.split("/")).getLast();
                        categoryIds.add(categoryId);
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                });
            }
        }
        latch.await(3, TimeUnit.SECONDS);
        Assertions.assertFalse(categoryIds.isEmpty());
        Assertions.assertEquals(5, categoryIds.size());
    }

    @Test
    void createsMultipleItemsAndMakesItFetchableById() throws Exception {
        String snacksCatId = createCategory("snacks", "something");
        String cookingCatId = createCategory("cooking", "something");
        String cleaningCatId = createCategory("cleaning_items", "something");
        String frozenCatId = createCategory("frozen_food", "something");

        System.out.println("snacksCatId: " + snacksCatId);
        System.out.println("cookingCatId: " + cookingCatId);
        System.out.println("cleaningCatId: " + cleaningCatId);
        System.out.println("frozenCatId: " + frozenCatId);

        Assertions.assertNotNull(snacksCatId);
        Assertions.assertNotNull(cookingCatId);
        Assertions.assertNotNull(cleaningCatId);
        Assertions.assertNotNull(frozenCatId);

        final String peanutPayload = REQUEST_BODY.replace("Sample Item", "Peanuts")
                .replace("10.0", "1.0")
                .replace("pieces", "box")
                .replace("food", "snacks")
                .replace("kitchen", "upstairs")
                .replace("categoryId", snacksCatId)
                .replace("pantry", "store room");
        final String washingLiquidPayload = REQUEST_BODY.replace("Sample Item", "Washing Liquid")
                .replace("10.0", "2.0")
                .replace("pieces", "bottles")
                .replace("food", "cleaning")
                .replace("categoryId", cleaningCatId)
                .replace("kitchen", "upstairs")
                .replace("pantry", "store room");

        final String oliveOilPayload = REQUEST_BODY.replace("Sample Item", "Olive Oil")
                .replace("10.0", "1.0")
                .replace("pieces", "bottles")
                .replace("food", "cooking")
                .replace("categoryId", cookingCatId)
                .replace("kitchen", "upstairs")
                .replace("pantry", "loft");

        final String vegetableOilPayload = REQUEST_BODY.replace("Sample Item", "Vegetable Oil")
                .replace("10.0", "1.0")
                .replace("pieces", "bottles")
                .replace("kitchen", "upstairs")
                .replace("food", "cooking")
                .replace("categoryId", cookingCatId)
                .replace("pantry", "loft");

        final String salmonPayload = REQUEST_BODY.replace("Sample Item", "Salmon")
                .replace("10.0", "1.0")
                .replace("pieces", "packet")
                .replace("categoryId", frozenCatId)
                .replace("food", "frozen food")
                .replace("pantry", "freezer");

        List.of(peanutPayload, washingLiquidPayload, oliveOilPayload, vegetableOilPayload, salmonPayload)
                .parallelStream()
                .forEach(payload -> {
                    String responseBody = null;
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
    }

    private String createCategory(String name, String description) throws Exception {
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

    @Test
    void createAndVerifyNewCategoryAndDuplicateCreateRequestWillNotAddAnewOne() throws Exception {

        String payload = """
                {
                 "name": "snacks",
                 "description": "packaged food to have at tea"
                }
                """;
        final String firstRequestLocation = mockMvc.perform(post("/v1/inventory/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(MockMvcResultMatchers.header().string("Location", notNullValue()))
                .andReturn()
                .getResponse()
                .getHeader("Location");

        final String secondRequestLocation = mockMvc.perform(post("/v1/inventory/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(MockMvcResultMatchers.header().string("Location", notNullValue()))
                .andReturn()
                .getResponse()
                .getHeader("Location");
        Assertions.assertEquals(firstRequestLocation, secondRequestLocation);
        assert firstRequestLocation != null;

        final String fetchAllCategoriesResponse = mockMvc.perform(get("/v1/inventory/categories"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode arrayNode = objectMapper.readTree(fetchAllCategoriesResponse);
        final JsonNode categories = arrayNode.get("categories");
        Assertions.assertNotNull(categories);
        long numberOfCategories = categories.asArray().valueStream()
                .filter(node -> node.get("name").asString().equals("snacks"))
                .count();
        Assertions.assertEquals(1l, numberOfCategories);

    }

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
