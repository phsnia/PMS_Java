package com.example.pms_java.Applications.Sandbox.OrderModule;

import com.example.pms_java.Infrastructures.Database.Drizzle;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
public class OrderRepository {
    private final Drizzle drizzle;

    public OrderRepository(Drizzle drizzle) {
        this.drizzle = drizzle;
    }

    public List<Order> findAll() {
        return drizzle.query("SELECT * FROM orders", Order.class);
    }

    public Order findById(UUID id) {
        return drizzle.query("SELECT * FROM orders WHERE id = ?1", Order.class, id)
                .stream()
                .findFirst()
                .orElse(null);
    }

    public Order save(Order order) {
        int updated = drizzle.update(
                "UPDATE orders SET status = ?1 WHERE id = ?2",
                order.getStatus(), order.getId());
        if (updated == 0) {
            drizzle.update(
                    "INSERT INTO orders (id, customer_id, total, status, created_at) VALUES (?1, ?2, ?3, ?4, ?5)",
                    order.getId(), order.getCustomerId(), order.getTotal(), order.getStatus(), order.getCreatedAt());
        }
        return order;
    }

    public void deleteById(UUID id) {
        drizzle.update("DELETE FROM orders WHERE id = ?1", id);
    }
}
