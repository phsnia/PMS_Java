package com.example.pms_java.SandBox.OrderModule;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.math.BigDecimal;
import java.util.UUID;

import com.example.pms_java.Applications.Sandbox.OrderModule.Order;
import com.example.pms_java.Applications.Sandbox.OrderModule.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class OrderModuleTest {
    @Autowired
    private OrderService service;

    @Test
    void createsAndUpdatesOrder() {
        UUID customerId = UUID.randomUUID();
        Order order = service.create(customerId, new BigDecimal("12.50"), null);

        assertNotNull(order.getId());
        assertEquals("pending", order.getStatus());

        Order updated = service.updateStatus(order.getId(), "paid");
        assertEquals("paid", updated.getStatus());
        assertEquals(customerId, updated.getCustomerId());
    }
}
