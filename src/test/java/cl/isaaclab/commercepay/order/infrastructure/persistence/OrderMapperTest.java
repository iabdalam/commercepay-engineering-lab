package cl.isaaclab.commercepay.order.infrastructure.persistence;

import cl.isaaclab.commercepay.order.domain.Order;
import cl.isaaclab.commercepay.order.domain.OrderItem;
import cl.isaaclab.commercepay.order.domain.OrderStatus;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class OrderMapperTest {

    private final OrderMapper mapper = new OrderMapper();

    @Test
    void shouldMapDomainOrderToEntity() {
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

        OrderEntity entity = mapper.toEntity(order);

        assertEquals(order.getId(), entity.getId());
        assertEquals(order.getCustomerId(), entity.getCustomerId());
        assertEquals(OrderStatus.CREATED, entity.getStatus());
        assertEquals(new BigDecimal("2000"), entity.getTotalAmount());

        assertEquals(1, entity.getItems().size());

        OrderItemEntity itemEntity = entity.getItems().get(0);

        assertEquals(item.getId(), itemEntity.getId());
        assertEquals(productId, itemEntity.getProductId());
        assertEquals(2, itemEntity.getQuantity());
        assertEquals(new BigDecimal("1000"), itemEntity.getUnitPrice());
        assertEquals(new BigDecimal("2000"), itemEntity.getSubtotal());
    }

    @Test
    void shouldMapEntityToDomainOrder() {
        UUID orderId = UUID.randomUUID();
        UUID customerId = UUID.randomUUID();
        UUID itemId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();

        OrderEntity entity = new OrderEntity(
                orderId,
                customerId,
                OrderStatus.CREATED,
                new BigDecimal("2000")
        );

        OrderItemEntity itemEntity = new OrderItemEntity(
                itemId,
                productId,
                2,
                new BigDecimal("1000"),
                new BigDecimal("2000")
        );

        entity.addItem(itemEntity);

        Order order = mapper.toDomain(entity);

        assertEquals(orderId, order.getId());
        assertEquals(customerId, order.getCustomerId());
        assertEquals(OrderStatus.CREATED, order.getStatus());
        assertEquals(new BigDecimal("2000"), order.getTotalAmount());

        assertEquals(1, order.getItems().size());

        OrderItem item = order.getItems().get(0);

        assertEquals(itemId, item.getId());
        assertEquals(productId, item.getProductId());
        assertEquals(2, item.getQuantity());
        assertEquals(new BigDecimal("1000"), item.getUnitPrice());
        assertEquals(new BigDecimal("2000"), item.getSubtotal());
    }
}