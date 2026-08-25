package cl.isaaclab.commercepay.order.application;

import java.util.List;
import java.util.UUID;

public record CreateOrderCommand(
        UUID customerId,
        List<CreateOrderItemCommand> items
) {
}