package cl.isaaclab.commercepay.order.application;

import cl.isaaclab.commercepay.order.domain.Order;
import cl.isaaclab.commercepay.order.domain.OrderItem;

import java.math.BigDecimal;
import java.util.List;

public class CreateOrderUseCase {

    private final OrderRepository orderRepository;
    private final ProductPriceProvider productPriceProvider;

    public CreateOrderUseCase(
            OrderRepository orderRepository,
            ProductPriceProvider productPriceProvider
    ) {
        this.orderRepository = orderRepository;
        this.productPriceProvider = productPriceProvider;
    }

    public Order execute(CreateOrderCommand command) {

        List<OrderItem> items = command.items().stream()
                .map(itemCommand -> {

                    BigDecimal unitPrice = productPriceProvider
                            .findPriceByProductId(itemCommand.productId())
                            .orElseThrow(() ->
                                    new ProductNotFoundException(itemCommand.productId())
                            );

                    return new OrderItem(
                            itemCommand.productId(),
                            itemCommand.quantity(),
                            unitPrice
                    );
                })
                .toList();

        Order order = new Order(
                command.customerId(),
                items
        );

        return orderRepository.save(order);
    }
}