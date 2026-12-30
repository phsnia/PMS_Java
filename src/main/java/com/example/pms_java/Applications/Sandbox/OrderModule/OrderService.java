package com.example.pms_java.Applications.Sandbox.OrderModule;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class OrderService {
    private final OrderRepository repository;

    public OrderService(OrderRepository repository) {
        this.repository = repository;
    }

    public List<Order> list() {
        return repository.findAll();
    }

    public Order get(UUID id) {
        Order order = repository.findById(id);
        if (order == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found");
        }
        return order;
    }

    public Order create(UUID customerId, BigDecimal total, String status) {
        if (customerId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "customerId is required");
        }
        if (total == null || total.signum() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "total must be >= 0");
        }
        String normalizedStatus = validStatus(status == null || status.isBlank() ? "pending" : status);
        return repository.save(new Order(customerId, total, normalizedStatus));
    }

    public Order updateStatus(UUID id, String status) {
        Order order = get(id);
        order.setStatus(validStatus(status));
        return repository.save(order);
    }

    public void delete(UUID id) {
        get(id);
        repository.deleteById(id);
    }

    private String validStatus(String status) {
        if (status == null || status.isBlank() || status.length() > 30) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "status must be 1..30 characters");
        }
        return status;
    }
}
