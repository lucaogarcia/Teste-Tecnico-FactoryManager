package com.industrial.gerenciamento.service;

import com.industrial.gerenciamento.entity.ProductComposition;
import com.industrial.gerenciamento.entity.RawMaterial;
import com.industrial.gerenciamento.entity.Product;
import com.industrial.gerenciamento.records.OptimizationResultDTO;
import com.industrial.gerenciamento.repository.RawMaterialRepository;
import com.industrial.gerenciamento.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class ProductionOptimizationService {

    private final ProductRepository productRepository;
    private final RawMaterialRepository rawMaterialRepository;

    public ProductionOptimizationService(ProductRepository productRepository,
                                         RawMaterialRepository rawMaterialRepository) {
        this.productRepository = productRepository;
        this.rawMaterialRepository = rawMaterialRepository;
    }

    public List<OptimizationResultDTO> optimize() {
        List<Product> products = new ArrayList<>(productRepository.findAllWithCompositions());
        if (products.isEmpty()) {
            return List.of();
        }

        Map<UUID, Double> stock = new HashMap<>();
        for (RawMaterial rawMaterial : rawMaterialRepository.findAll()) {
            stock.put(rawMaterial.getId(), rawMaterial.getStockQuantity());
        }

        products.removeIf(product -> product.getCompositions().isEmpty());
        if (products.isEmpty()) {
            return List.of();
        }

        products.sort(Comparator.comparingDouble(Product::getPrice).reversed()
                .thenComparing(Product::getCode));

        OptimizationSolution bestSolution = new OptimizationSolution(new int[products.size()], 0.0);
        searchBestPlan(products, stock, 0, new int[products.size()], 0.0, bestSolution);

        List<OptimizationResultDTO> results = new ArrayList<>();
        for (int i = 0; i < products.size(); i++) {
            int quantity = bestSolution.quantities[i];
            if (quantity <= 0) {
                continue;
            }
            Product product = products.get(i);
            double totalRevenue = product.getPrice() * quantity;
            results.add(new OptimizationResultDTO(
                    product.getId(),
                    product.getCode(),
                    product.getName(),
                    product.getPrice(),
                    quantity,
                    totalRevenue
            ));
        }

        results.sort(Comparator.comparingDouble(OptimizationResultDTO::totalRevenue).reversed()
                .thenComparing(OptimizationResultDTO::productCode));
        return results;
    }

    private void searchBestPlan(List<Product> products,
                                Map<UUID, Double> stock,
                                int productIndex,
                                int[] currentQuantities,
                                double currentRevenue,
                                OptimizationSolution bestSolution) {
        if (productIndex == products.size()) {
            if (isBetterSolution(currentQuantities, currentRevenue, bestSolution)) {
                bestSolution.quantities = currentQuantities.clone();
                bestSolution.revenue = currentRevenue;
            }
            return;
        }

        double optimisticRevenue = currentRevenue + calculateUpperBound(products, stock, productIndex);
        if (optimisticRevenue + 1e-9 < bestSolution.revenue) {
            return;
        }

        Product product = products.get(productIndex);
        int maxProducible = calculateMaxProducible(product, stock);

        for (int quantity = maxProducible; quantity >= 0; quantity--) {
            if (quantity > 0) {
                consumeStock(stock, product, quantity);
            }

            currentQuantities[productIndex] = quantity;
            searchBestPlan(
                    products,
                    stock,
                    productIndex + 1,
                    currentQuantities,
                    currentRevenue + (product.getPrice() * quantity),
                    bestSolution
            );

            if (quantity > 0) {
                restoreStock(stock, product, quantity);
            }
        }

        currentQuantities[productIndex] = 0;
    }

    private double calculateUpperBound(List<Product> products, Map<UUID, Double> stock, int startIndex) {
        double upperBound = 0.0;
        for (int i = startIndex; i < products.size(); i++) {
            upperBound += products.get(i).getPrice() * calculateMaxProducible(products.get(i), stock);
        }
        return upperBound;
    }

    private int calculateMaxProducible(Product product, Map<UUID, Double> stock) {
        int maxProducible = Integer.MAX_VALUE;
        for (ProductComposition composition : product.getCompositions()) {
            UUID materialId = composition.getRawMaterial().getId();
            double available = stock.getOrDefault(materialId, 0.0);
            double required = composition.getRequiredQuantity();
            int possible = (int) Math.floor(available / required);
            maxProducible = Math.min(maxProducible, possible);
        }
        return maxProducible == Integer.MAX_VALUE ? 0 : maxProducible;
    }

    private void consumeStock(Map<UUID, Double> stock, Product product, int quantity) {
        for (ProductComposition composition : product.getCompositions()) {
            UUID materialId = composition.getRawMaterial().getId();
            double consumed = composition.getRequiredQuantity() * quantity;
            stock.merge(materialId, -consumed, Double::sum);
        }
    }

    private void restoreStock(Map<UUID, Double> stock, Product product, int quantity) {
        for (ProductComposition composition : product.getCompositions()) {
            UUID materialId = composition.getRawMaterial().getId();
            double restored = composition.getRequiredQuantity() * quantity;
            stock.merge(materialId, restored, Double::sum);
        }
    }

    private boolean isBetterSolution(int[] candidateQuantities, double candidateRevenue, OptimizationSolution bestSolution) {
        int revenueComparison = Double.compare(candidateRevenue, bestSolution.revenue);
        if (revenueComparison != 0) {
            return revenueComparison > 0;
        }

        int candidateProductCount = countManufacturedProducts(candidateQuantities);
        int bestProductCount = countManufacturedProducts(bestSolution.quantities);
        if (candidateProductCount != bestProductCount) {
            return candidateProductCount < bestProductCount;
        }

        int candidateTotalUnits = countTotalUnits(candidateQuantities);
        int bestTotalUnits = countTotalUnits(bestSolution.quantities);
        if (candidateTotalUnits != bestTotalUnits) {
            return candidateTotalUnits > bestTotalUnits;
        }

        for (int i = 0; i < candidateQuantities.length; i++) {
            if (candidateQuantities[i] != bestSolution.quantities[i]) {
                return candidateQuantities[i] > bestSolution.quantities[i];
            }
        }

        return false;
    }

    private int countManufacturedProducts(int[] quantities) {
        int count = 0;
        for (int quantity : quantities) {
            if (quantity > 0) {
                count++;
            }
        }
        return count;
    }

    private int countTotalUnits(int[] quantities) {
        int total = 0;
        for (int quantity : quantities) {
            total += quantity;
        }
        return total;
    }

    private static class OptimizationSolution {
        private int[] quantities;
        private double revenue;

        private OptimizationSolution(int[] quantities, double revenue) {
            this.quantities = quantities;
            this.revenue = revenue;
        }
    }
}
