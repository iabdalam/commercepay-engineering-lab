package cl.isaaclab.commercepay.order.application;

import cl.isaaclab.commercepay.order.domain.Order;

import java.util.Optional;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GetOrderUseCase {

    private final OrderRepository orderRepository;
    private final OrderCache orderCache;
    private static final Logger log =
            LoggerFactory.getLogger(GetOrderUseCase.class);

    public GetOrderUseCase(
            OrderRepository orderRepository,
            OrderCache orderCache
    ) {
        this.orderRepository = orderRepository;
        this.orderCache = orderCache;
    }

    public Order execute(UUID orderId) {

        Optional<Order> cachedOrder = findInCache(orderId);

        if (cachedOrder.isPresent()) {
            return cachedOrder.get();
        }

        Order order = orderRepository
                .findById(orderId)
                .orElseThrow(() ->
                        new OrderNotFoundException(orderId)
                );

        saveInCache(order);

        return order;
    }

    private Optional<Order> findInCache(UUID orderId) {
        try {
            Optional<Order> cachedOrder = orderCache.findById(orderId);

            if (cachedOrder.isPresent()) {
                log.debug("Cache hit for order {}", orderId);
            } else {
                log.debug("Cache miss for order {}", orderId);
            }

            return cachedOrder;

        } catch (RuntimeException exception) {
            log.warn(
                    "Cache read failed for order {}. Falling back to repository.",
                    orderId,
                    exception
            );

            return Optional.empty();
        }
    }

    private void saveInCache(Order order) {
        try {
            orderCache.save(order);

            log.debug(
                    "Order {} stored in cache",
                    order.getId()
            );

        } catch (RuntimeException exception) {
            log.warn(
                    "Cache write failed for order {}. Continuing without cache.",
                    order.getId(),
                    exception
            );
        }
    }
}