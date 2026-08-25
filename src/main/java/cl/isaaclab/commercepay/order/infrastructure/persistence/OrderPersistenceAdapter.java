package cl.isaaclab.commercepay.order.infrastructure.persistence;

import cl.isaaclab.commercepay.order.application.OrderRepository;
import cl.isaaclab.commercepay.order.domain.Order;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class OrderPersistenceAdapter implements OrderRepository {

    private final SpringDataOrderRepository springDataOrderRepository;
    private final OrderMapper orderMapper;

    public OrderPersistenceAdapter(
            SpringDataOrderRepository springDataOrderRepository,
            OrderMapper orderMapper
    ) {
        this.springDataOrderRepository = springDataOrderRepository;
        this.orderMapper = orderMapper;
    }

    @Override
    public Order save(Order order) {
        OrderEntity entity = orderMapper.toEntity(order);

        OrderEntity savedEntity =
                springDataOrderRepository.save(entity);

        return orderMapper.toDomain(savedEntity);
    }

    @Override
    public Optional<Order> findById(UUID id) {
        return springDataOrderRepository
                .findById(id)
                .map(orderMapper::toDomain);
    }
}