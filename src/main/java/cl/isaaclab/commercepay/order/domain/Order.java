package cl.isaaclab.commercepay.order.domain;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class Order {
    private UUID id;
    private UUID customerId;
    private OrderStatus status;
    private List<OrderItem> items;
    private BigDecimal totalAmount;

    public Order(UUID customerId, List<OrderItem> items) {
        validate(customerId, items);

        this.id = UUID.randomUUID();
        this.customerId = customerId;
        this.items = List.copyOf(items);
        this.status = OrderStatus.CREATED;
        this.totalAmount = calculateTotal(this.items);
    }

    private Order(
            UUID id,
            UUID customerId,
            OrderStatus status,
            List<OrderItem> items
    ) {
        if (id == null) {
            throw new IllegalArgumentException("Order ID must not be null");
        }

        if (status == null) {
            throw new IllegalArgumentException("Order status must not be null");
        }

        validate(customerId, items);

        this.id = id;
        this.customerId = customerId;
        this.status = status;
        this.items = List.copyOf(items);
        this.totalAmount = calculateTotal(this.items);
    }

    public static Order restore(
            UUID id,
            UUID customerId,
            OrderStatus status,
            List<OrderItem> items
    ) {
        return new Order(
                id,
                customerId,
                status,
                items
        );
    }

    private static void validate(
            UUID customerId,
            List<OrderItem> items
    ) {
        if (customerId == null) {
            throw new IllegalArgumentException(
                    "Customer ID must not be null"
            );
        }

        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException(
                    "Items must not be empty"
            );
        }

        Set<UUID> productIds = new HashSet<>();

        for (OrderItem item : items) {
            if (item == null) {
                throw new IllegalArgumentException(
                        "Order item must not be null"
                );
            }

            if (!productIds.add(item.getProductId())) {
                throw new IllegalArgumentException(
                        "Duplicate product is not allowed"
                );
            }
        }
    }

    private static BigDecimal calculateTotal(
            List<OrderItem> items
    ) {
        return items.stream()
                .map(OrderItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public UUID getId() {
        return id;
    }

    public UUID getCustomerId() {
        return customerId;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }
}