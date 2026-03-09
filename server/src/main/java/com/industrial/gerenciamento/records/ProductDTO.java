package com.industrial.gerenciamento.records;

import java.util.List;
import java.util.UUID;

public record ProductDTO(
        UUID id,
        String code,
        String name,
        double price,
        List<ProductCompositionDTO> compositions
) {}
