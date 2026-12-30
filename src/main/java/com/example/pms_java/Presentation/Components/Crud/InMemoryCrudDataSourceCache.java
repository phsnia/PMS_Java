package com.example.pms_java.Presentation.Components.Crud;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @brief Thread-safe in-memory `CrudDataSourceCache`.
 */
public final class InMemoryCrudDataSourceCache implements CrudDataSourceCache {
    private final Map<Object, Object> values = new ConcurrentHashMap<>();

    @Override
    public Optional<Object> get(Object key) {
        return Optional.ofNullable(values.get(Objects.requireNonNull(key, "key")));
    }

    @Override
    public void put(Object key, Object value) {
        values.put(Objects.requireNonNull(key, "key"), Objects.requireNonNull(value, "value"));
    }

    @Override
    public void invalidate(Object key) {
        if (key != null) {
            values.remove(key);
        }
    }
}
