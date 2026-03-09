package com.industrial.gerenciamento.records;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.UUID;

public record ProductCompositionRequest(
        @NotNull UUID rawMaterialId,
        @Positive double requiredQuantity
) {}
