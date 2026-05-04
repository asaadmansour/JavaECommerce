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
}
