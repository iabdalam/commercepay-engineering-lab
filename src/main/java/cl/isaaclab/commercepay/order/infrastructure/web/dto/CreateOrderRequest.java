package cl.isaaclab.commercepay.order.infrastructure.web.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;
import io.swagger.v3.oas.annotations.media.Schema;

public record CreateOrderRequest(

        @Schema(
                description = "Customer identifier",
                example = "550e8400-e29b-41d4-a716-446655440000"
        )
        @NotNull
        UUID customerId,

        @Schema(
                description = "Products included in the order"
        )
        @NotEmpty
        List<@Valid CreateOrderItemRequest> items
) {
}