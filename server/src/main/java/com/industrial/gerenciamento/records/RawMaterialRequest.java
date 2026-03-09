package com.industrial.gerenciamento.records;

import com.industrial.gerenciamento.entity.enums.UnitType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record RawMaterialRequest(
        @NotBlank String code,
        @NotBlank String name,
        @PositiveOrZero double stockQuantity,
        @NotNull UnitType unit
) {}
