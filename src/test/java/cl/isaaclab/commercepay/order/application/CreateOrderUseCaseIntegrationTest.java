package cl.isaaclab.commercepay.order.application;

import cl.isaaclab.commercepay.order.domain.Order;
import cl.isaaclab.commercepay.product.infrastructure.persistence.ProductEntity;
import cl.isaaclab.commercepay.product.infrastructure.persistence.SpringDataProductRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
@Transactional
class CreateOrderUseCaseIntegrationTest {

    @Autowired
    private CreateOrderUseCase createOrderUseCase;

    @Autowired
    private SpringDataProductRepository productRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Test
    void shouldCreateAndPersistOrderUsingCurrentProductPrice() {
        UUID productId = UUID.randomUUID();
        UUID customerId = UUID.randomUUID();

        ProductEntity product = new ProductEntity(
                productId,
                "Mechanical Keyboard",
                new BigDecimal("25000")
        );

        productRepository.save(product);

        CreateOrderCommand command = new CreateOrderCommand(
                customerId,
                List.of(
                        new CreateOrderItemCommand(
                                productId,
                                2
                        )
                )
        );

        Order result = createOrderUseCase.execute(command);

        assertNotNull(result.getId());
        assertEquals(customerId, result.getCustomerId());
        assertEquals(1, result.getItems().size());

        assertEquals(
                new BigDecimal("25000"),
                result.getItems().get(0).getUnitPrice()
        );

        assertEquals(
                new BigDecimal("50000"),
                result.getTotalAmount()
        );

        Order persistedOrder = orderRepository
                .findById(result.getId())
                .orElseThrow();

        assertEquals(result.getId(), persistedOrder.getId());
        assertEquals(customerId, persistedOrder.getCustomerId());
        assertEquals(new BigDecimal("50000"), persistedOrder.getTotalAmount());

        assertEquals(1, persistedOrder.getItems().size());

        assertEquals(
                productId,
                persistedOrder.getItems().get(0).getProductId()
        );

        assertEquals(
                new BigDecimal("25000"),
                persistedOrder.getItems().get(0).getUnitPrice()
        );
    }
}