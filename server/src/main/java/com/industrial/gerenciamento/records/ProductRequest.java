package com.industrial.gerenciamento.records;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Positive;

import java.util.List;

public record ProductRequest(
        @NotBlank String code,
        @NotBlank String name,
        @Positive double price,
        @NotEmpty @Valid List<ProductCompositionRequest> compositions
) {}
