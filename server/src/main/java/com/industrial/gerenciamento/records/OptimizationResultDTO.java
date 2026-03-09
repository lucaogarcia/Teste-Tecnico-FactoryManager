package com.industrial.gerenciamento.records;

import java.util.UUID;

public record OptimizationResultDTO(
        UUID productId,
        String productCode,
        String productName,
        double unitPrice,
        int quantityToManufacture,
        double totalRevenue
) {}
