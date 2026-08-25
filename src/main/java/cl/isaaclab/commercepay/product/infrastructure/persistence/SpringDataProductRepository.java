package cl.isaaclab.commercepay.product.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SpringDataProductRepository
        extends JpaRepository<ProductEntity, UUID> {
}