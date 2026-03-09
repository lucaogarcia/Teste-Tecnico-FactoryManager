package com.industrial.gerenciamento.repository;

import com.industrial.gerenciamento.entity.ProductComposition;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface ProductCompositionRepository extends JpaRepository<ProductComposition, UUID> {
    void deleteByProductId(UUID productId);
}
