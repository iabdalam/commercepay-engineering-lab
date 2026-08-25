package cl.isaaclab.commercepay.order.application;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

public interface ProductPriceProvider {

    Optional<BigDecimal> findPriceByProductId(UUID productId);
}