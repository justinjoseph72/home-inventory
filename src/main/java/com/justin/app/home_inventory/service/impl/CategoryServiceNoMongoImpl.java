package com.justin.app.home_inventory.service.impl;

import java.util.List;

import com.justin.app.home_inventory.domain.Category;
import com.justin.app.home_inventory.service.CategoryService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(name = "spring.mongodb.enabled", havingValue = "false")
class CategoryServiceNoMongoImpl implements CategoryService {

    @Override
    public List<Category> findAllCategories() {
        return List.of();
    }

    @Override
    public Category findCategoryById(String id) {
        return null;
    }

    @Override
    public Category findCategoryByName(String name) {
        return null;
    }

    @Override
    public void createNewCategory(Category category) {

    }
}
