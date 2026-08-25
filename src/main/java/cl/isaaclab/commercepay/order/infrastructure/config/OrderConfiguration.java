package cl.isaaclab.commercepay.order.infrastructure.config;

import cl.isaaclab.commercepay.order.application.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import cl.isaaclab.commercepay.order.application.OrderCache;

@Configuration
public class OrderConfiguration {

    @Bean
    public CreateOrderUseCase createOrderUseCase(
            OrderRepository orderRepository,
            ProductPriceProvider productPriceProvider
    ) {
        return new CreateOrderUseCase(
                orderRepository,
                productPriceProvider
        );
    }

    @Bean
    public GetOrderUseCase getOrderUseCase(
            OrderRepository orderRepository,
            OrderCache orderCache
    ) {
        return new GetOrderUseCase(
                orderRepository,
                orderCache
        );
    }
}