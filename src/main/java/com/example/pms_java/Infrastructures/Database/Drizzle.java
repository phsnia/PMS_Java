package com.example.pms_java.Infrastructures.Database;

import java.util.List;

public interface Drizzle {
    boolean checkConnection();

    <T> List<T> query(String sql, Class<T> type, Object... params);

    int update(String sql, Object... params);
}
