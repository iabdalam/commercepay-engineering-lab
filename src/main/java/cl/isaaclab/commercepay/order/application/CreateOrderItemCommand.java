package cl.isaaclab.commercepay.order.application;

import java.util.UUID;

public record CreateOrderItemCommand(
        UUID productId,
        int quantity
) {
}