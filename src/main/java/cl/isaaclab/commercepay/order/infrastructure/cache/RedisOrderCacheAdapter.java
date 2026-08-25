package cl.isaaclab.commercepay.order.infrastructure.cache;

import cl.isaaclab.commercepay.order.application.OrderCache;
import cl.isaaclab.commercepay.order.domain.Order;
import cl.isaaclab.commercepay.order.domain.OrderItem;
import tools.jackson.databind.json.JsonMapper;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class RedisOrderCacheAdapter implements OrderCache {

    private static final String KEY_PREFIX = "orders:";
    private static final Duration TTL = Duration.ofMinutes(10);

    private final StringRedisTemplate redisTemplate;
    private final JsonMapper jsonMapper;

    public RedisOrderCacheAdapter(
            StringRedisTemplate redisTemplate,
            JsonMapper jsonMapper
    ) {
        this.redisTemplate = redisTemplate;
        this.jsonMapper = jsonMapper;
    }

    @Override
    public Optional<Order> findById(UUID id) {
        String value = redisTemplate
                .opsForValue()
                .get(key(id));

        if (value == null) {
            return Optional.empty();
        }

        try {
            OrderCacheData data =
                    jsonMapper.readValue(value, OrderCacheData.class);

            return Optional.of(toDomain(data));

        } catch (Exception exception) {
            throw new IllegalStateException(
                    "Failed to read order from cache",
                    exception
            );
        }
    }

    @Override
    public void save(Order order) {
        try {
            OrderCacheData data = toCacheData(order);

            String value =
                    jsonMapper.writeValueAsString(data);

            redisTemplate
                    .opsForValue()
                    .set(
                            key(order.getId()),
                            value,
                            TTL
                    );

        } catch (Exception exception) {
            throw new IllegalStateException(
                    "Failed to save order to cache",
                    exception
            );
        }
    }

    @Override
    public void evict(UUID id) {
        redisTemplate.delete(key(id));
    }

    private String key(UUID id) {
        return KEY_PREFIX + id;
    }

    private OrderCacheData toCacheData(Order order) {
        List<OrderItemCacheData> items =
                order.getItems().stream()
                        .map(item -> new OrderItemCacheData(
                                item.getId(),
                                item.getProductId(),
                                item.getQuantity(),
                                item.getUnitPrice()
                        ))
                        .toList();

        return new OrderCacheData(
                order.getId(),
                order.getCustomerId(),
                order.getStatus(),
                items
        );
    }

    private Order toDomain(OrderCacheData data) {
        List<OrderItem> items =
                data.items().stream()
                        .map(item -> OrderItem.restore(
                                item.id(),
                                item.productId(),
                                item.quantity(),
                                item.unitPrice()
                        ))
                        .toList();

        return Order.restore(
                data.id(),
                data.customerId(),
                data.status(),
                items
        );
    }
}