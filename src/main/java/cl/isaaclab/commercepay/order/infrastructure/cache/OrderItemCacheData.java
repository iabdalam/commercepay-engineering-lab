package cl.isaaclab.commercepay.order.infrastructure.cache;

import java.math.BigDecimal;
import java.util.UUID;

public record OrderItemCacheData(
        UUID id,
        UUID productId,
        int quantity,
        BigDecimal unitPrice
) {
}