package com.justin.app.home_inventory.service;

import java.util.List;

import com.justin.app.home_inventory.domain.Category;

public interface CategoryService {

    List<Category> findAllCategories();

    Category findCategoryById(String id);

    Category findCategoryByName(String name);

    void createNewCategory(Category category);
}
