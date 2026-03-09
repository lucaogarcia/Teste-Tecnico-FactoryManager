package com.industrial.gerenciamento.records;

import com.industrial.gerenciamento.entity.enums.UnitType;

import java.util.UUID;

public record RawMaterialDTO(
        UUID id,
        String code,
        String name,
        double stockQuantity,
        UnitType unit
) {}
