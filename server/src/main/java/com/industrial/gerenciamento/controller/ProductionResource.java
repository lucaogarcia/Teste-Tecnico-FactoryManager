package com.industrial.gerenciamento.controller;

import com.industrial.gerenciamento.records.OptimizationResultDTO;
import com.industrial.gerenciamento.service.ProductionOptimizationService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/production")
public class ProductionResource {

    private final ProductionOptimizationService service;

    public ProductionResource(ProductionOptimizationService service) {
        this.service = service;
    }

    @GetMapping("/optimize")
    public List<OptimizationResultDTO> optimize() {
        return service.optimize();
    }
}
