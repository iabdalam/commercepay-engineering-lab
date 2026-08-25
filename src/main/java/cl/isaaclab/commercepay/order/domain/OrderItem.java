package cl.isaaclab.commercepay.order.domain;

import java.math.BigDecimal;
import java.util.UUID;

public class OrderItem {
    private UUID id;
    private UUID productId;
    private int quantity;
    private BigDecimal unitPrice;
    private BigDecimal subtotal;

    public OrderItem(UUID productId, int quantity, BigDecimal unitPrice) {
        validate(productId, quantity, unitPrice);

        this.id = UUID.randomUUID();
        this.productId = productId;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.subtotal = unitPrice.multiply(BigDecimal.valueOf(quantity));
    }

    private OrderItem(
            UUID id,
            UUID productId,
            int quantity,
            BigDecimal unitPrice
    ) {
        if (id == null) {
            throw new IllegalArgumentException("Order item ID must not be null");
        }

        validate(productId, quantity, unitPrice);

        this.id = id;
        this.productId = productId;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.subtotal = unitPrice.multiply(BigDecimal.valueOf(quantity));
    }

    public static OrderItem restore(
            UUID id,
            UUID productId,
            int quantity,
            BigDecimal unitPrice
    ) {
        return new OrderItem(
                id,
                productId,
                quantity,
                unitPrice
        );
    }

    private static void validate(
            UUID productId,
            int quantity,
            BigDecimal unitPrice
    ) {
        if (productId == null) {
            throw new IllegalArgumentException("Product ID must not be null");
        }

        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }

        if (unitPrice == null) {
            throw new IllegalArgumentException("Unit price must not be null");
        }

        if (unitPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Unit price must not be negative");
        }
    }

    public UUID getId() {
        return id;
    }

    public UUID getProductId() {
        return productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }
}