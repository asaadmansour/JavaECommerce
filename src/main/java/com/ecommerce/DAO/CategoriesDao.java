package com.ecommerce.DAO;

import com.ecommerce.model.Category;
import com.ecommerce.util.Hibernate;
import jakarta.persistence.EntityManager;

import java.util.List;


public class CategoriesDao {
    public Category findById(Long id) {
        try (EntityManager em = Hibernate.getEntityManager()) {
            return em.find(Category.class, id);
        }
    }
    public List<Category> findAll() {
        try (EntityManager em = Hibernate.getEntityManager()) {
            return em.createQuery("FROM Category", Category.class).getResultList();
        }
    }
}

