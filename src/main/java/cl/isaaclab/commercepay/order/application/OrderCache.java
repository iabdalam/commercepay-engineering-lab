package cl.isaaclab.commercepay.order.application;

import cl.isaaclab.commercepay.order.domain.Order;

import java.util.Optional;
import java.util.UUID;

public interface OrderCache {

    Optional<Order> findById(UUID id);

    void save(Order order);

    void evict(UUID id);
}