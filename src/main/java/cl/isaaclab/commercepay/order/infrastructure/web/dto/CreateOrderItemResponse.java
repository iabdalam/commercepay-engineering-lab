package cl.isaaclab.commercepay.order.infrastructure.web.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record CreateOrderItemResponse(
        UUID id,
        UUID productId,
        int quantity,
        BigDecimal unitPrice,
        BigDecimal subtotal
) {
}