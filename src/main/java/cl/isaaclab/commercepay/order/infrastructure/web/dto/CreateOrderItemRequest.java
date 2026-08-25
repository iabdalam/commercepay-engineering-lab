package cl.isaaclab.commercepay.order.infrastructure.web.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.UUID;
import io.swagger.v3.oas.annotations.media.Schema;

public record CreateOrderItemRequest(

        @Schema(
                description = "Product identifier",
                example = "7f477788-62f8-4d68-a780-123456789abc"
        )
        @NotNull
        UUID productId,

        @Schema(
                description = "Number of units requested",
                example = "2",
                minimum = "1"
        )
        @Positive
        int quantity
) {
}