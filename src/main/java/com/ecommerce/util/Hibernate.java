package com.ecommerce.util;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.util.Map;

public class Hibernate {
    private static final EntityManagerFactory emf =
            Persistence.createEntityManagerFactory("ecommercePU", Map.of(
                "jakarta.persistence.jdbc.url", EnvConfig.get("DB_URL"),
                "jakarta.persistence.jdbc.user", EnvConfig.get("DB_USER"),
                "jakarta.persistence.jdbc.password", EnvConfig.get("DB_PASSWORD")
            ));

    public static EntityManager getEntityManager() {
        return emf.createEntityManager();
    }
}
