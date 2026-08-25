package cl.isaaclab.commercepay.order.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class OrderTest {

    @Test
    void shouldCreateOrderWithInitialStateAndCalculateTotalAmount() {
        OrderItem item1 = new OrderItem(
                UUID.randomUUID(),
                2,
                BigDecimal.valueOf(1500)
        );

        OrderItem item2 = new OrderItem(
                UUID.randomUUID(),
                1,
                BigDecimal.valueOf(2000)
        );

        Order order = new Order(
                UUID.randomUUID(),
                List.of(item1, item2)
        );

        assertNotNull(order.getId());
        assertEquals(OrderStatus.CREATED, order.getStatus());
        assertEquals(2, order.getItems().size());
        assertEquals(
                0,
                BigDecimal.valueOf(5000)
                        .compareTo(order.getTotalAmount())
        );
    }

    @Test
    void shouldRejectNullCustomerId() {
        OrderItem item = new OrderItem(
                UUID.randomUUID(),
                1,
                BigDecimal.valueOf(1000)
        );

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Order(
                        null,
                        List.of(item)
                )
        );

        assertEquals(
                "Customer ID must not be null",
                exception.getMessage()
        );
    }

    @Test
    void shouldRejectNullItems() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Order(
                        UUID.randomUUID(),
                        null
                )
        );
    }

    @Test
    void shouldRejectEmptyItems() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Order(
                        UUID.randomUUID(),
                        List.of()
                )
        );
    }

    @Test
    void shouldRejectNullOrderItem() {
        List<OrderItem> items = new ArrayList<>();
        items.add(null);

        assertThrows(
                IllegalArgumentException.class,
                () -> new Order(
                        UUID.randomUUID(),
                        items
                )
        );
    }

    @Test
    void shouldRejectDuplicateProducts() {
        UUID productId = UUID.randomUUID();

        OrderItem item1 = new OrderItem(
                productId,
                1,
                BigDecimal.valueOf(1000)
        );

        OrderItem item2 = new OrderItem(
                productId,
                2,
                BigDecimal.valueOf(1000)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new Order(
                        UUID.randomUUID(),
                        List.of(item1, item2)
                )
        );
    }

    @Test
    void shouldProtectItemsFromExternalModification() {
        List<OrderItem> items = new ArrayList<>();

        items.add(
                new OrderItem(
                        UUID.randomUUID(),
                        1,
                        BigDecimal.valueOf(1000)
                )
        );

        Order order = new Order(
                UUID.randomUUID(),
                items
        );

        items.clear();

        assertEquals(1, order.getItems().size());
    }

    @Test
    void shouldExposeItemsAsUnmodifiableList() {
        OrderItem item = new OrderItem(
                UUID.randomUUID(),
                1,
                BigDecimal.valueOf(1000)
        );

        Order order = new Order(
                UUID.randomUUID(),
                List.of(item)
        );

        assertThrows(
                UnsupportedOperationException.class,
                () -> order.getItems().clear()
        );
    }

    @Test
    void shouldRestoreExistingOrderWithSameIdAndStatus() {
        UUID orderId = UUID.randomUUID();
        UUID customerId = UUID.randomUUID();

        OrderItem item1 = OrderItem.restore(
                UUID.randomUUID(),
                UUID.randomUUID(),
                2,
                new BigDecimal("1000")
        );

        OrderItem item2 = OrderItem.restore(
                UUID.randomUUID(),
                UUID.randomUUID(),
                3,
                new BigDecimal("500")
        );

        Order order = Order.restore(
                orderId,
                customerId,
                OrderStatus.CREATED,
                List.of(item1, item2)
        );

        assertEquals(orderId, order.getId());
        assertEquals(customerId, order.getCustomerId());
        assertEquals(OrderStatus.CREATED, order.getStatus());
        assertEquals(2, order.getItems().size());
        assertEquals(new BigDecimal("3500"), order.getTotalAmount());
    }

    @Test
    void shouldFailWhenRestoringOrderWithNullId() {
        UUID customerId = UUID.randomUUID();

        OrderItem item = new OrderItem(
                UUID.randomUUID(),
                1,
                new BigDecimal("1000")
        );

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> Order.restore(
                        null,
                        customerId,
                        OrderStatus.CREATED,
                        List.of(item)
                )
        );

        assertEquals(
                "Order ID must not be null",
                exception.getMessage()
        );
    }

    @Test
    void shouldFailWhenRestoringOrderWithNullStatus() {
        UUID orderId = UUID.randomUUID();
        UUID customerId = UUID.randomUUID();

        OrderItem item = new OrderItem(
                UUID.randomUUID(),
                1,
                new BigDecimal("1000")
        );

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> Order.restore(
                        orderId,
                        customerId,
                        null,
                        List.of(item)
                )
        );

        assertEquals(
                "Order status must not be null",
                exception.getMessage()
        );
    }
}