package com.industrial.gerenciamento;

import com.industrial.gerenciamento.entity.ProductComposition;
import com.industrial.gerenciamento.entity.RawMaterial;
import com.industrial.gerenciamento.entity.Product;
import com.industrial.gerenciamento.entity.enums.UnitType;
import com.industrial.gerenciamento.records.OptimizationResultDTO;
import com.industrial.gerenciamento.repository.RawMaterialRepository;
import com.industrial.gerenciamento.repository.ProductRepository;
import com.industrial.gerenciamento.service.ProductionOptimizationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductionOptimizationServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private RawMaterialRepository rawMaterialRepository;

    private ProductionOptimizationService service;

    @BeforeEach
    void setUp() {
        service = new ProductionOptimizationService(productRepository, rawMaterialRepository);
    }

    private RawMaterial buildRawMaterial(String code, double stockQuantity) {
        return RawMaterial.builder()
                .id(UUID.randomUUID())
                .code(code)
                .name("RM " + code)
                .stockQuantity(stockQuantity)
                .unit(UnitType.KILOGRAMS)
                .build();
    }

    private Product buildProduct(String code, double price, List<ProductComposition> compositions) {
        Product product = Product.builder()
                .id(UUID.randomUUID())
                .code(code)
                .name("Product " + code)
                .price(price)
                .build();
        compositions.forEach(c -> {
            c.setProduct(product);
            product.getCompositions().add(c);
        });
        return product;
    }

    private ProductComposition buildComposition(RawMaterial rawMaterial, double requiredQuantity) {
        return ProductComposition.builder()
                .rawMaterial(rawMaterial)
                .requiredQuantity(requiredQuantity)
                .build();
    }

    @Test
    void shouldReturnEmptyWhenNoProducts() {
        when(productRepository.findAllWithCompositions()).thenReturn(List.of());

        List<OptimizationResultDTO> results = service.optimize();

        assertThat(results).isEmpty();
        verifyNoInteractions(rawMaterialRepository);
    }

    @Test
    void shouldProduceMaximumUnitsOfMostValuable() {
        RawMaterial rm = buildRawMaterial("RM-01", 100.0);
        Product product = buildProduct("P-01", 50.0, List.of(buildComposition(rm, 10.0)));

        when(productRepository.findAllWithCompositions()).thenReturn(List.of(product));
        when(rawMaterialRepository.findAll()).thenReturn(List.of(rm));

        List<OptimizationResultDTO> results = service.optimize();

        assertThat(results).hasSize(1);
        assertThat(results.get(0).quantityToManufacture()).isEqualTo(10);
        assertThat(results.get(0).totalRevenue()).isEqualTo(500.0);
    }

    @Test
    void shouldResolveConflictPrioritizingMostValuable() {
        RawMaterial rm = buildRawMaterial("RM-01", 50.0);
        Product mostValuable = buildProduct("P-01", 100.0, List.of(buildComposition(rm, 50.0)));
        Product lessValuable = buildProduct("P-02", 30.0, List.of(buildComposition(rm, 50.0)));

        when(productRepository.findAllWithCompositions()).thenReturn(List.of(lessValuable, mostValuable));
        when(rawMaterialRepository.findAll()).thenReturn(List.of(rm));

        List<OptimizationResultDTO> results = service.optimize();

        assertThat(results).hasSize(1);
        assertThat(results.get(0).productCode()).isEqualTo("P-01");
        assertThat(results.get(0).quantityToManufacture()).isEqualTo(1);
    }

    @Test
    void shouldPreferCombinationWithHigherTotalRevenueOverHighestUnitPrice() {
        RawMaterial rm = buildRawMaterial("RM-01", 10.0);
        Product premium = buildProduct("P-01", 10.0, List.of(buildComposition(rm, 10.0)));
        Product standard = buildProduct("P-02", 6.0, List.of(buildComposition(rm, 5.0)));

        when(productRepository.findAllWithCompositions()).thenReturn(List.of(premium, standard));
        when(rawMaterialRepository.findAll()).thenReturn(List.of(rm));

        List<OptimizationResultDTO> results = service.optimize();

        assertThat(results).hasSize(1);
        assertThat(results.get(0).productCode()).isEqualTo("P-02");
        assertThat(results.get(0).quantityToManufacture()).isEqualTo(2);
        assertThat(results.get(0).totalRevenue()).isEqualTo(12.0);
    }

    @Test
    void shouldCombineProductsWhenCombinationBeatsSingleProductPlan() {
        RawMaterial rm = buildRawMaterial("RM-01", 10.0);
        Product productA = buildProduct("P-01", 9.0, List.of(buildComposition(rm, 6.0)));
        Product productB = buildProduct("P-02", 7.0, List.of(buildComposition(rm, 4.0)));

        when(productRepository.findAllWithCompositions()).thenReturn(List.of(productA, productB));
        when(rawMaterialRepository.findAll()).thenReturn(List.of(rm));

        List<OptimizationResultDTO> results = service.optimize();

        assertThat(results).hasSize(2);
        assertThat(results).extracting(OptimizationResultDTO::productCode)
                .containsExactly("P-01", "P-02");
        assertThat(results).extracting(OptimizationResultDTO::quantityToManufacture)
                .containsExactly(1, 1);
        assertThat(results).extracting(OptimizationResultDTO::totalRevenue)
                .containsExactly(9.0, 7.0);
    }

    @Test
    void shouldReturnEmptyWhenInsufficientStock() {
        RawMaterial rm = buildRawMaterial("RM-01", 0.0);
        Product product = buildProduct("P-01", 50.0, List.of(buildComposition(rm, 10.0)));

        when(productRepository.findAllWithCompositions()).thenReturn(List.of(product));
        when(rawMaterialRepository.findAll()).thenReturn(List.of(rm));

        List<OptimizationResultDTO> results = service.optimize();

        assertThat(results).isEmpty();
    }

    @Test
    void shouldHandleMultipleProductsWithDifferentMaterials() {
        RawMaterial rm1 = buildRawMaterial("RM-01", 30.0);
        RawMaterial rm2 = buildRawMaterial("RM-02", 20.0);
        Product p1 = buildProduct("P-01", 80.0, List.of(buildComposition(rm1, 10.0)));
        Product p2 = buildProduct("P-02", 50.0, List.of(buildComposition(rm2, 5.0)));

        when(productRepository.findAllWithCompositions()).thenReturn(List.of(p1, p2));
        when(rawMaterialRepository.findAll()).thenReturn(List.of(rm1, rm2));

        List<OptimizationResultDTO> results = service.optimize();

        assertThat(results).hasSize(2);
        OptimizationResultDTO r1 = results.stream()
                .filter(r -> r.productCode().equals("P-01")).findFirst().orElseThrow();
        assertThat(r1.quantityToManufacture()).isEqualTo(3);
        OptimizationResultDTO r2 = results.stream()
                .filter(r -> r.productCode().equals("P-02")).findFirst().orElseThrow();
        assertThat(r2.quantityToManufacture()).isEqualTo(4);
    }

    @Test
    void shouldNotModifyActualStock() {
        RawMaterial rm = buildRawMaterial("RM-01", 100.0);
        Product product = buildProduct("P-01", 50.0, List.of(buildComposition(rm, 10.0)));

        when(productRepository.findAllWithCompositions()).thenReturn(List.of(product));
        when(rawMaterialRepository.findAll()).thenReturn(List.of(rm));

        service.optimize();

        verify(rawMaterialRepository, never()).save(any());
        verify(rawMaterialRepository, never()).saveAll(any());
        assertThat(rm.getStockQuantity()).isEqualTo(100.0);
    }
}
