package cl.isaaclab.commercepay.product.infrastructure.persistence;

import cl.isaaclab.commercepay.order.application.ProductPriceProvider;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

@Component
public class ProductPricePersistenceAdapter
        implements ProductPriceProvider {

    private final SpringDataProductRepository productRepository;

    public ProductPricePersistenceAdapter(
            SpringDataProductRepository productRepository
    ) {
        this.productRepository = productRepository;
    }

    @Override
    public Optional<BigDecimal> findPriceByProductId(UUID productId) {
        return productRepository
                .findById(productId)
                .map(ProductEntity::getPrice);
    }
}