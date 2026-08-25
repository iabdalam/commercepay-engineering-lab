package cl.isaaclab.commercepay.order.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class OrderItemTest {

    @Test
    void shouldCreateOrderItemAndCalculateSubtotal() {
        UUID productId = UUID.randomUUID();

        OrderItem item = new OrderItem(
                productId,
                2,
                BigDecimal.valueOf(1500)
        );

        assertNotNull(item.getId());
        assertEquals(productId, item.getProductId());
        assertEquals(2, item.getQuantity());
        assertEquals(0, BigDecimal.valueOf(1500).compareTo(item.getUnitPrice()));
        assertEquals(0, BigDecimal.valueOf(3000).compareTo(item.getSubtotal()));
    }

    @Test
    void shouldRejectNullProductId() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new OrderItem(
                        null,
                        1,
                        BigDecimal.valueOf(1000)
                )
        );

        assertEquals("Product ID must not be null", exception.getMessage());
    }

    @Test
    void shouldRejectZeroQuantity() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new OrderItem(
                        UUID.randomUUID(),
                        0,
                        BigDecimal.valueOf(1000)
                )
        );

        assertEquals("Quantity must be greater than zero", exception.getMessage());
    }

    @Test
    void shouldRejectNegativeQuantity() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new OrderItem(
                        UUID.randomUUID(),
                        -1,
                        BigDecimal.valueOf(1000)
                )
        );
    }

    @Test
    void shouldRejectNullUnitPrice() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new OrderItem(
                        UUID.randomUUID(),
                        1,
                        null
                )
        );
    }

    @Test
    void shouldRejectNegativeUnitPrice() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new OrderItem(
                        UUID.randomUUID(),
                        1,
                        BigDecimal.valueOf(-1000)
                )
        );
    }

    @Test
    void shouldAllowZeroUnitPrice() {
        OrderItem item = new OrderItem(
                UUID.randomUUID(),
                1,
                BigDecimal.ZERO
        );

        assertEquals(0, BigDecimal.ZERO.compareTo(item.getSubtotal()));
    }

    @Test
    void shouldRestoreExistingOrderItemWithSameId() {
        UUID id = UUID.randomUUID();
        UUID productId = UUID.randomUUID();

        OrderItem item = OrderItem.restore(
                id,
                productId,
                2,
                new BigDecimal("1000")
        );

        assertEquals(id, item.getId());
        assertEquals(productId, item.getProductId());
        assertEquals(2, item.getQuantity());
        assertEquals(new BigDecimal("1000"), item.getUnitPrice());
        assertEquals(new BigDecimal("2000"), item.getSubtotal());
    }

    @Test
    void shouldFailWhenRestoringOrderItemWithNullId() {
        UUID productId = UUID.randomUUID();

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> OrderItem.restore(
                        null,
                        productId,
                        2,
                        new BigDecimal("1000")
                )
        );

        assertEquals(
                "Order item ID must not be null",
                exception.getMessage()
        );
    }
}