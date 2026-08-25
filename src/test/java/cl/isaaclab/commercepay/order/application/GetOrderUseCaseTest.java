package cl.isaaclab.commercepay.order.application;

import cl.isaaclab.commercepay.order.domain.Order;
import cl.isaaclab.commercepay.order.domain.OrderItem;
import cl.isaaclab.commercepay.order.domain.OrderStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class GetOrderUseCaseTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderCache orderCache;

    private GetOrderUseCase getOrderUseCase;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        getOrderUseCase = new GetOrderUseCase(
                orderRepository,
                orderCache
        );
    }

    @Test
    void shouldReturnOrderFromCacheWhenPresent() {
        UUID orderId = UUID.randomUUID();

        OrderItem item = new OrderItem(
                UUID.randomUUID(),
                1,
                new BigDecimal("1000")
        );

        Order order = Order.restore(
                orderId,
                UUID.randomUUID(),
                cl.isaaclab.commercepay.order.domain.OrderStatus.CREATED,
                List.of(item)
        );

        when(orderCache.findById(orderId))
                .thenReturn(Optional.of(order));

        Order result = getOrderUseCase.execute(orderId);

        assertEquals(orderId, result.getId());

        verify(orderCache).findById(orderId);

        verifyNoInteractions(orderRepository);

        verify(orderCache, never()).save(any());
    }

    @Test
    void shouldLoadFromRepositoryAndCacheWhenCacheMisses() {
        UUID orderId = UUID.randomUUID();

        OrderItem item = new OrderItem(
                UUID.randomUUID(),
                1,
                new BigDecimal("1000")
        );

        Order order = Order.restore(
                orderId,
                UUID.randomUUID(),
                cl.isaaclab.commercepay.order.domain.OrderStatus.CREATED,
                List.of(item)
        );

        when(orderCache.findById(orderId))
                .thenReturn(Optional.empty());

        when(orderRepository.findById(orderId))
                .thenReturn(Optional.of(order));

        Order result = getOrderUseCase.execute(orderId);

        assertEquals(orderId, result.getId());

        verify(orderCache).findById(orderId);
        verify(orderRepository).findById(orderId);
        verify(orderCache).save(order);
    }

    @Test
    void shouldLoadFromRepositoryWhenCacheFails() {
        UUID orderId = UUID.randomUUID();

        OrderItem item = new OrderItem(
                UUID.randomUUID(),
                1,
                new BigDecimal("1000")
        );

        Order order = Order.restore(
                orderId,
                UUID.randomUUID(),
                OrderStatus.CREATED,
                List.of(item)
        );

        when(orderCache.findById(orderId))
                .thenThrow(new RuntimeException("Redis unavailable"));

        when(orderRepository.findById(orderId))
                .thenReturn(Optional.of(order));

        Order result = getOrderUseCase.execute(orderId);

        assertEquals(orderId, result.getId());

        verify(orderCache).findById(orderId);
        verify(orderRepository).findById(orderId);
    }

    @Test
    void shouldReturnOrderWhenCacheSaveFails() {
        UUID orderId = UUID.randomUUID();

        OrderItem item = new OrderItem(
                UUID.randomUUID(),
                1,
                new BigDecimal("1000")
        );

        Order order = Order.restore(
                orderId,
                UUID.randomUUID(),
                OrderStatus.CREATED,
                List.of(item)
        );

        when(orderCache.findById(orderId))
                .thenReturn(Optional.empty());

        when(orderRepository.findById(orderId))
                .thenReturn(Optional.of(order));

        doThrow(new RuntimeException("Redis unavailable"))
                .when(orderCache)
                .save(order);

        Order result = getOrderUseCase.execute(orderId);

        assertEquals(orderId, result.getId());

        verify(orderRepository).findById(orderId);
        verify(orderCache).save(order);
    }
}