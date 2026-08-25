package cl.isaaclab.commercepay.order.infrastructure.web.dto;

import cl.isaaclab.commercepay.order.domain.OrderStatus;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record CreateOrderResponse(
        UUID id,
        UUID customerId,
        OrderStatus status,
        BigDecimal totalAmount,
        List<CreateOrderItemResponse> items
) {
}