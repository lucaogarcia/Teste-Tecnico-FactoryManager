package com.industrial.gerenciamento.service;

import com.industrial.gerenciamento.entity.ProductComposition;
import com.industrial.gerenciamento.entity.RawMaterial;
import com.industrial.gerenciamento.entity.Product;
import com.industrial.gerenciamento.records.ProductCompositionRequest;
import com.industrial.gerenciamento.records.ProductDTO;
import com.industrial.gerenciamento.records.ProductRequest;
import com.industrial.gerenciamento.repository.ProductCompositionRepository;
import com.industrial.gerenciamento.repository.RawMaterialRepository;
import com.industrial.gerenciamento.repository.ProductRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final RawMaterialRepository rawMaterialRepository;
    private final ProductCompositionRepository compositionRepository;

    public ProductService(ProductRepository productRepository,
                          RawMaterialRepository rawMaterialRepository,
                          ProductCompositionRepository compositionRepository) {
        this.productRepository = productRepository;
        this.rawMaterialRepository = rawMaterialRepository;
        this.compositionRepository = compositionRepository;
    }

    public List<ProductDTO> findAll() {
        return productRepository.findAllWithCompositions().stream().map(Product::toDTO).toList();
    }

    public ProductDTO findById(UUID id) {
        return productRepository.findByIdWithCompositions(id)
                .map(Product::toDTO)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
    }

    @Transactional
    public ProductDTO create(ProductRequest request) {
        if (productRepository.existsByCode(request.code())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Code already in use");
        }
        Product product = Product.toEntity(request);
        addCompositions(product, request.compositions());
        return productRepository.save(product).toDTO();
    }

    @Transactional
    public ProductDTO update(UUID id, ProductRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
        if (!product.getCode().equals(request.code()) && productRepository.existsByCode(request.code())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Code already in use");
        }
        compositionRepository.deleteByProductId(id);
        product.getCompositions().clear();
        product.setCode(request.code());
        product.setName(request.name());
        product.setPrice(request.price());
        addCompositions(product, request.compositions());
        return productRepository.save(product).toDTO();
    }

    public void delete(UUID id) {
        if (!productRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found");
        }
        productRepository.deleteById(id);
    }

    private void addCompositions(Product product, List<ProductCompositionRequest> compositions) {
        for (ProductCompositionRequest req : compositions) {
            RawMaterial rawMaterial = rawMaterialRepository.findById(req.rawMaterialId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                            "Raw material not found: " + req.rawMaterialId()));
            ProductComposition composition = ProductComposition.builder()
                    .product(product)
                    .rawMaterial(rawMaterial)
                    .requiredQuantity(req.requiredQuantity())
                    .build();
            product.getCompositions().add(composition);
        }
    }
}
