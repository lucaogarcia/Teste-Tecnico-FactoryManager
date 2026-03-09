package com.industrial.gerenciamento.records;

import com.industrial.gerenciamento.entity.enums.UnitType;

import java.util.UUID;

public record ProductCompositionDTO(
        UUID rawMaterialId,
        String rawMaterialName,
        UnitType rawMaterialUnit,
        double requiredQuantity
) {}
