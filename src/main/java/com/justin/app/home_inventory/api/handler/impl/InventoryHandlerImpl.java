package com.justin.app.home_inventory.api.handler.impl;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

import com.justin.app.home_inventory.api.handler.InventoryHandler;
import com.justin.app.home_inventory.api.model.CategoryResponse;
import com.justin.app.home_inventory.api.model.CreateCategory;
import com.justin.app.home_inventory.api.model.CreateItemRequest;
import com.justin.app.home_inventory.api.model.CreateItemResponse;
import com.justin.app.home_inventory.api.model.InventoryCategoryResponse;
import com.justin.app.home_inventory.api.model.LocatedAt;
import com.justin.app.home_inventory.domain.Category;
import com.justin.app.home_inventory.domain.Location;
import com.justin.app.home_inventory.domain.NewItem;
import com.justin.app.home_inventory.domain.PersistedItem;
import com.justin.app.home_inventory.domain.Stock;
import com.justin.app.home_inventory.service.CategoryService;
import com.justin.app.home_inventory.service.InventoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
class InventoryHandlerImpl implements InventoryHandler {

    private final InventoryService inventoryService;

    private final CategoryService categoryService;

    private final ReentrantLock createCategoryLock = new ReentrantLock();

    @Override
    public CreateItemResponse saveNewItem(CreateItemRequest request) {

        final Category categoryById = categoryService.findCategoryById(request.item().category());

        NewItem newItem = NewItem.builder()
                .stock(new Stock(request.item().quantity(), request.item().unit()))
                .name(request.item().name())
                .description(request.item().description())
                .categoryId(categoryById.id())
                .location(new Location(request.item().locatedAt().area(), request.item().locatedAt().place()))
                .build();
        final PersistedItem item = inventoryService.createNewItem(newItem);

        final CreateItemResponse response = CreateItemResponse.builder()
                .id(item.id())
                .quantity(item.getStock().quantity())
                .category(CategoryResponse.builder()
                        .id(categoryById.id())
                        .name(categoryById.name())
                        .description(categoryById.description())
                        .build())
                .unit(item.getStock().unit())
                .name(item.name())
                .description(item.description())
                .locatedAt(new LocatedAt(item.getLocation().room(), item.getLocation().section()))
                .createdAt(item.createdAt().toString())
                .build();
        log.info("New Item '{}' with id '{}' created successfully", item.name(), item.id());
        return response;
    }

    @Override
    public CategoryResponse createCategory(CreateCategory createCategory) {

        try {
            if (!createCategoryLock.tryLock(2, TimeUnit.SECONDS)) {
                log.error("create category failed as lock not acquired within the time");
                throw new RuntimeException("create category failed as lock not acquired within the time");
            }
            List<Category> categories = categoryService.findAllCategories();
            final var existingCategory = categories.stream()
                    .filter(category -> category.name().equalsIgnoreCase(createCategory.name()))
                    .findAny();

            return existingCategory
                    .map(category -> {
                        final String id = category.id();
                        log.info("Category with name '{}' exists. Returning category with id '{}'", createCategory.name(), id);
                        return getCategoryResponse(category);
                    })
                    .orElseGet(() -> {
                        Category newCategory = new Category(UUID.randomUUID().toString(), createCategory.name(), createCategory.description());
                        categoryService.createNewCategory(newCategory);
                        log.info("Category with name '{}' created successfully with id '{}'", newCategory.name(), newCategory.id());
                        return getCategoryResponse(newCategory);
                    });

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        } finally {
            createCategoryLock.unlock();
        }
    }

    private CategoryResponse getCategoryResponse(Category category) {
        return CategoryResponse.builder()
                .id(category.id())
                .name(category.name())
                .description(category.description())
                .build();
    }

    @Override
    public InventoryCategoryResponse fetchAllCategories() {
        List<Category> categories = categoryService.findAllCategories();

        return InventoryCategoryResponse.builder()
                .categories(categories.stream()
                        .map(category -> CategoryResponse
                                .builder().name(category.name())
                                .id(category.id())
                                .description(category.description())
                                .build())
                        .toList())
                .build();
    }

    @Override
    public CategoryResponse fetchCategoryById(String id) {
        Category category = categoryService.findCategoryById(id);

        return CategoryResponse.builder().name(category.name()).id(category.id()).build();

    }

    @Override
    public List<PersistedItem> findAllItemsForCategory(String categoryId) {
        return inventoryService.findItemsForCategoryId(categoryId);
    }
}
