package com.industrial.gerenciamento.service;

import com.industrial.gerenciamento.entity.RawMaterial;
import com.industrial.gerenciamento.records.RawMaterialDTO;
import com.industrial.gerenciamento.records.RawMaterialRequest;
import com.industrial.gerenciamento.repository.RawMaterialRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
public class RawMaterialService {

    private final RawMaterialRepository repository;

    public RawMaterialService(RawMaterialRepository repository) {
        this.repository = repository;
    }

    public List<RawMaterialDTO> findAll() {
        return repository.findAll().stream().map(RawMaterial::toDTO).toList();
    }

    public RawMaterialDTO findById(UUID id) {
        return repository.findById(id)
                .map(RawMaterial::toDTO)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Raw material not found"));
    }

    public RawMaterialDTO create(RawMaterialRequest request) {
        if (repository.existsByCode(request.code())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Code already in use");
        }
        return repository.save(RawMaterial.toEntity(request)).toDTO();
    }

    public RawMaterialDTO update(UUID id, RawMaterialRequest request) {
        RawMaterial entity = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Raw material not found"));
        if (!entity.getCode().equals(request.code()) && repository.existsByCode(request.code())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Code already in use");
        }
        entity.setCode(request.code());
        entity.setName(request.name());
        entity.setStockQuantity(request.stockQuantity());
        entity.setUnit(request.unit());
        return repository.save(entity).toDTO();
    }

    public void delete(UUID id) {
        if (!repository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Raw material not found");
        }
        repository.deleteById(id);
    }
}
