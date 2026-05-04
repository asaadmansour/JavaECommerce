package com.ecommerce.service;

import com.ecommerce.DAO.CategoriesDao;
import com.ecommerce.model.Category;

import java.util.List;

public class CategoriesService {
    private CategoriesDao categoriesDao;
    public CategoriesService(CategoriesDao categoriesDao) {
        this.categoriesDao = categoriesDao;
    }
    public List<Category> getCategories() {
       return categoriesDao.findAll();
    }
    public Category getCategory(Long id) {
        return categoriesDao.findById(id);
    }
    public Category addCategory(String name, String slug) {
        if (name == null || name.trim().isEmpty())
            throw new IllegalArgumentException("Category name is required");

        if (name.trim().length() > 100)
            throw new IllegalArgumentException("Category name must not exceed 100 characters");

        if (slug == null || slug.trim().isEmpty())
            throw new IllegalArgumentException("Category slug is required");

        if (slug.trim().length() > 120)
            throw new IllegalArgumentException("Category slug must not exceed 120 characters");

        Category category = new Category();
        category.setName(name.trim());
        category.setSlug(slug.trim().toLowerCase());
        categoriesDao.addCategory(category);
        return category;
    }
    public Category deleteCategoryById(Long id) {
        Category category = categoriesDao.findById(id);
        if (category == null)
            throw new IllegalArgumentException("Category not found");
        categoriesDao.deleteCategory(category);
        return category;
    }

    public Category updateCategory(Long id, String name, String slug) {
        Category category = categoriesDao.findById(id);
        if (category == null)
            throw new IllegalArgumentException("Category not found");

        if (name != null && !name.trim().isEmpty()) {
            if (name.trim().length() > 100)
                throw new IllegalArgumentException("Category name must not exceed 100 characters");
            category.setName(name.trim());
        }

        if (slug != null && !slug.trim().isEmpty()) {
            if (slug.trim().length() > 120)
                throw new IllegalArgumentException("Category slug must not exceed 120 characters");
            category.setSlug(slug.trim().toLowerCase());
        }

        return categoriesDao.updateCategory(category);
    }
}
