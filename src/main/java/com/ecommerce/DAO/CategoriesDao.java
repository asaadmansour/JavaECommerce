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
    public void addCategory(Category category) {
        try (EntityManager em = Hibernate.getEntityManager()) {
            em.getTransaction().begin();
            em.persist(category);
            em.getTransaction().commit();
        }
    }
    public void deleteCategory(Category category) {
        try (EntityManager em = Hibernate.getEntityManager()) {
            em.getTransaction().begin();
            Category managed = em.merge(category);
            em.remove(managed);
            em.getTransaction().commit();
        }
    }
    public Category updateCategory(Category category) {
        try (EntityManager em = Hibernate.getEntityManager()) {
            em.getTransaction().begin();
            Category updated = em.merge(category);
            em.getTransaction().commit();
            return updated;
        }
    }
}

