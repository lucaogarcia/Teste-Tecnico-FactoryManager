package com.industrial.gerenciamento.entity;

import com.industrial.gerenciamento.entity.enums.UnitType;
import com.industrial.gerenciamento.records.RawMaterialDTO;
import com.industrial.gerenciamento.records.RawMaterialRequest;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "raw_material")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class RawMaterial {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @EqualsAndHashCode.Include
    @Column(nullable = false, unique = true, length = 50)
    private String code;

    @Column(nullable = false)
    private String name;

    @Column(name = "stock_quantity", nullable = false)
    private double stockQuantity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private UnitType unit;

    public RawMaterialDTO toDTO() {
        return new RawMaterialDTO(id, code, name, stockQuantity, unit);
    }

    public static RawMaterial toEntity(RawMaterialRequest request) {
        return RawMaterial.builder()
                .code(request.code())
                .name(request.name())
                .stockQuantity(request.stockQuantity())
                .unit(request.unit())
                .build();
    }
}
