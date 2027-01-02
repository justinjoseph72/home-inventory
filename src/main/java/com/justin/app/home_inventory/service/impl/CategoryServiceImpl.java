package com.justin.app.home_inventory.service.impl;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicReference;

import com.justin.app.home_inventory.data.model.inventory.ItemCategory;
import com.justin.app.home_inventory.data.model.inventory.ItemCategoryRepository;
import com.justin.app.home_inventory.domain.Category;
import com.justin.app.home_inventory.domain.PersistedItem;
import com.justin.app.home_inventory.service.CategoryService;
import com.justin.app.home_inventory.service.errors.ResourceNotFoundException;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

/***
 * We do not epect to have a lot of categories at a given time so just having a cache is good
 *
 */

@Service
@Slf4j
@ConditionalOnProperty(name = "spring.mongodb.enabled", havingValue = "true")
class CategoryServiceImpl implements CategoryService {

    @Autowired
    private ItemCategoryRepository itemCategoryRepository;

    private AtomicReference<List<Category>> categories;

    @PostConstruct
    public void init() {
        categories = new AtomicReference<>(new CopyOnWriteArrayList<>(fetchFromDb()));
    }

    private @NonNull List<Category> fetchFromDb() {
        try {
            return itemCategoryRepository.findAll()
                    .stream()
                    .map(category -> Category.builder()
                            .id(category.getId())
                            .name(category.getName())
                            .description(category.getDescription())
                            .build())
                    .toList();
        } catch (Exception e) {
            log.warn("unable to load all categories. Setting as empty list", e);
            return List.of();

        }
    }

    @Override
    public List<Category> findAllCategories() {
        refresh();
        return categories.get();
    }

    private void refresh() {
        categories.set(new CopyOnWriteArrayList<>(fetchFromDb()));
    }

    @Override
    public Category findCategoryById(String id) {
        return categories.get().stream()
                .filter(category -> category.id().equals(id))
                .findAny()
                .orElseThrow(() -> {
                    log.warn("Category with id {} not found", id);
                    return new ResourceNotFoundException("Category", id);
                });
    }

    @Override
    public Category findCategoryByName(String name) {
        return categories.get().stream()
                .filter(category -> category.name().equalsIgnoreCase(name))
                .findAny()
                .orElseThrow(() -> {
                    log.warn("Category with name {} not found", name);
                    return new ResourceNotFoundException("Category", name);
                });
    }

    @Override
    public void createNewCategory(Category category) {
        final ItemCategory itemCategory = ItemCategory.builder()
                .id(category.id()).name(category.name()).description(category.description()).build();
        itemCategoryRepository.save(itemCategory);
        Thread.ofVirtual().start(this::refresh);

    }

}
