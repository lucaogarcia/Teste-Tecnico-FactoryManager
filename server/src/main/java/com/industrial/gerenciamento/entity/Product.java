package com.industrial.gerenciamento.entity;

import com.industrial.gerenciamento.records.ProductDTO;
import com.industrial.gerenciamento.records.ProductRequest;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "product")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @EqualsAndHashCode.Include
    @Column(nullable = false, unique = true, length = 50)
    private String code;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private double price;

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<ProductComposition> compositions = new ArrayList<>();

    public ProductDTO toDTO() {
        return new ProductDTO(
                id, code, name, price,
                compositions.stream().map(ProductComposition::toDTO).toList()
        );
    }

    public static Product toEntity(ProductRequest request) {
        return Product.builder()
                .code(request.code())
                .name(request.name())
                .price(request.price())
                .build();
    }
}
