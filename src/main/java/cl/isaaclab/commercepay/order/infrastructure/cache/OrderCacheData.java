package cl.isaaclab.commercepay.order.infrastructure.cache;

import cl.isaaclab.commercepay.order.domain.OrderStatus;

import java.util.List;
import java.util.UUID;

public record OrderCacheData(
        UUID id,
        UUID customerId,
        OrderStatus status,
        List<OrderItemCacheData> items
) {
}