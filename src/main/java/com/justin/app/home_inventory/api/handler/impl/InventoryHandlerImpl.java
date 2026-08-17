package com.justin.app.home_inventory.api.handler.impl;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

import com.justin.app.home_inventory.api.handler.InventoryHandler;
import com.justin.app.home_inventory.api.model.CreateCategory;
import com.justin.app.home_inventory.api.model.InventoryCategoryResponse;
import com.justin.app.home_inventory.api.model.CreateItemRequest;
import com.justin.app.home_inventory.api.model.CreateItemResponse;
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
                .category(categoryById.id())
                .location(new Location(request.item().locatedAt().area(), request.item().locatedAt().place()))
                .build();
        final PersistedItem item = inventoryService.createNewItem(newItem);

        final CreateItemResponse response = CreateItemResponse.builder()
                .id(item.id())
                .quantity(item.getStock().quantity())
                .category(item.getCategory())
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
    public String createCategory(CreateCategory createCategory) {

        try {
            if(!createCategoryLock.tryLock(2, TimeUnit.SECONDS)) {
                log.error("create category failed as lock not acquired within the time");
                throw new RuntimeException("create category failed as lock not acquired within the time");
            }
            List<Category> categories = categoryService.findAllCategories();
            final var existingCategoryId = categories.stream()
                    .filter(category -> category.name().equalsIgnoreCase(createCategory.name()))
                    .map(Category::id)
                    .findAny();
            if (existingCategoryId.isPresent()) {
                final String id = existingCategoryId.get();
                log.info("Category with name '{}' exists. Returning category with id '{}'", createCategory.name(), id);
                return id;
            }
            Category newCategory = new Category(UUID.randomUUID().toString(), createCategory.name(), createCategory.description());
            categoryService.createNewCategory(newCategory);
            return newCategory.id();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        } finally {
            createCategoryLock.unlock();
        }
    }

    @Override
    public InventoryCategoryResponse fetchAllCategories() {
        List<Category> categories = categoryService.findAllCategories();

        return InventoryCategoryResponse.builder()
                .categories(categories.stream()
                        .map(category -> InventoryCategoryResponse.CategoryResponse
                                .builder().name(category.name())
                                .id(category.id())
                                .description(category.description())
                                .build())
                        .toList())
                .build();
    }

    @Override
    public InventoryCategoryResponse.CategoryResponse fetchCategoryById(String id) {
        Category category = categoryService.findCategoryById(id);

        return InventoryCategoryResponse.CategoryResponse.builder().name(category.name()).id(category.id()).build();

    }
}
