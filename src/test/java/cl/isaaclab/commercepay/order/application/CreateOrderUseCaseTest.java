package cl.isaaclab.commercepay.order.application;

import cl.isaaclab.commercepay.order.domain.Order;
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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class CreateOrderUseCaseTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ProductPriceProvider productPriceProvider;

    private CreateOrderUseCase createOrderUseCase;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        createOrderUseCase = new CreateOrderUseCase(
                orderRepository,
                productPriceProvider
        );
    }

    @Test
    void shouldCreateOrderWithCurrentProductPrice() {
        UUID customerId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();

        CreateOrderCommand command = new CreateOrderCommand(
                customerId,
                List.of(
                        new CreateOrderItemCommand(productId, 2)
                )
        );

        when(productPriceProvider.findPriceByProductId(productId))
                .thenReturn(Optional.of(new BigDecimal("1000")));

        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Order result = createOrderUseCase.execute(command);

        assertEquals(customerId, result.getCustomerId());
        assertEquals(OrderStatus.CREATED, result.getStatus());
        assertEquals(new BigDecimal("2000"), result.getTotalAmount());

        assertEquals(1, result.getItems().size());

        assertEquals(productId, result.getItems().get(0).getProductId());
        assertEquals(2, result.getItems().get(0).getQuantity());
        assertEquals(new BigDecimal("1000"), result.getItems().get(0).getUnitPrice());
        assertEquals(new BigDecimal("2000"), result.getItems().get(0).getSubtotal());
    }

    @Test
    void shouldFailWhenProductDoesNotExist() {
        UUID customerId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();

        CreateOrderCommand command = new CreateOrderCommand(
                customerId,
                List.of(
                        new CreateOrderItemCommand(productId, 2)
                )
        );

        when(productPriceProvider.findPriceByProductId(productId))
                .thenReturn(Optional.empty());

        assertThrows(
                ProductNotFoundException.class,
                () -> createOrderUseCase.execute(command)
        );

        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void shouldCreateOrderWithMultipleProductsAndCalculateTotal() {
        UUID customerId = UUID.randomUUID();

        UUID productId1 = UUID.randomUUID();
        UUID productId2 = UUID.randomUUID();

        CreateOrderCommand command = new CreateOrderCommand(
                customerId,
                List.of(
                        new CreateOrderItemCommand(productId1, 2),
                        new CreateOrderItemCommand(productId2, 3)
                )
        );

        when(productPriceProvider.findPriceByProductId(productId1))
                .thenReturn(Optional.of(new BigDecimal("1000")));

        when(productPriceProvider.findPriceByProductId(productId2))
                .thenReturn(Optional.of(new BigDecimal("500")));

        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Order result = createOrderUseCase.execute(command);

        assertEquals(2, result.getItems().size());
        assertEquals(new BigDecimal("3500"), result.getTotalAmount());

        verify(productPriceProvider).findPriceByProductId(productId1);
        verify(productPriceProvider).findPriceByProductId(productId2);

        verify(orderRepository).save(any(Order.class));
    }
}