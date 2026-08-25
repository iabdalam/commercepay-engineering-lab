package cl.isaaclab.commercepay.order.application;

import cl.isaaclab.commercepay.order.domain.Order;

import java.util.Optional;
import java.util.UUID;

public interface OrderRepository {

    Order save(Order order);

    Optional<Order> findById(UUID id);
}