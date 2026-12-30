package com.example.pms_java.Infrastructures.Database;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceException;
import jakarta.persistence.Query;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class HibernateDatabase implements Drizzle {
    private final EntityManager entityManager;

    public HibernateDatabase(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public boolean checkConnection() {
        try {
            return ((Number) entityManager.createNativeQuery("select 1").getSingleResult()).intValue() == 1;
        } catch (PersistenceException e) {
            return false;
        }
    }

    @Override
    public <T> List<T> query(String sql, Class<T> type, Object... params) {
        Query query = entityManager.createNativeQuery(sql, type);
        bind(query, params);
        @SuppressWarnings("unchecked")
        List<T> result = query.getResultList();
        return result;
    }

    @Override
    public int update(String sql, Object... params) {
        Query query = entityManager.createNativeQuery(sql);
        bind(query, params);
        return query.executeUpdate();
    }

    private void bind(Query query, Object... params) {
        for (int i = 0; i < params.length; i++) {
            query.setParameter(i + 1, params[i]);
        }
    }
}
