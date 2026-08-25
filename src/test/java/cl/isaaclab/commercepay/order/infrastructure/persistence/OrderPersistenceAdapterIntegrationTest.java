package cl.isaaclab.commercepay.order.infrastructure.persistence;

import cl.isaaclab.commercepay.order.domain.Order;
import cl.isaaclab.commercepay.order.domain.OrderItem;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class OrderPersistenceAdapterIntegrationTest {

    @Autowired
    private OrderPersistenceAdapter orderPersistenceAdapter;

    @Test
    void shouldSaveAndFindOrderById() {
        UUID customerId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();

        OrderItem item = new OrderItem(
                productId,
                2,
                new BigDecimal("1000")
        );

        Order order = new Order(
                customerId,
                List.of(item)
        );

        Order savedOrder =
                orderPersistenceAdapter.save(order);

        Optional<Order> foundOrder =
                orderPersistenceAdapter.findById(savedOrder.getId());

        assertTrue(foundOrder.isPresent());

        Order result = foundOrder.get();

        assertEquals(order.getId(), result.getId());
        assertEquals(customerId, result.getCustomerId());
        assertEquals(order.getStatus(), result.getStatus());
        assertEquals(new BigDecimal("2000"), result.getTotalAmount());

        assertEquals(1, result.getItems().size());

        OrderItem resultItem = result.getItems().get(0);

        assertEquals(item.getId(), resultItem.getId());
        assertEquals(productId, resultItem.getProductId());
        assertEquals(2, resultItem.getQuantity());
        assertEquals(new BigDecimal("1000"), resultItem.getUnitPrice());
        assertEquals(new BigDecimal("2000"), resultItem.getSubtotal());
    }
}