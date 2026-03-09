package com.industrial.gerenciamento.entity;

import com.industrial.gerenciamento.records.ProductCompositionDTO;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "product_composition")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class ProductComposition {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "raw_material_id", nullable = false)
    private RawMaterial rawMaterial;

    @Column(name = "required_quantity", nullable = false)
    private double requiredQuantity;

    public ProductCompositionDTO toDTO() {
        return new ProductCompositionDTO(
                rawMaterial.getId(),
                rawMaterial.getName(),
                rawMaterial.getUnit(),
                requiredQuantity
        );
    }
}
