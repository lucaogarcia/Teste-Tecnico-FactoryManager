package com.industrial.gerenciamento.repository;

import com.industrial.gerenciamento.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProductRepository extends JpaRepository<Product, UUID> {
    boolean existsByCode(String code);

    @Query("SELECT DISTINCT p FROM Product p LEFT JOIN FETCH p.compositions c LEFT JOIN FETCH c.rawMaterial")
    List<Product> findAllWithCompositions();

    @Query("SELECT DISTINCT p FROM Product p LEFT JOIN FETCH p.compositions c LEFT JOIN FETCH c.rawMaterial WHERE p.id = :id")
    Optional<Product> findByIdWithCompositions(UUID id);
}
