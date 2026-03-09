package com.industrial.gerenciamento.controller;

import com.industrial.gerenciamento.records.RawMaterialDTO;
import com.industrial.gerenciamento.records.RawMaterialRequest;
import com.industrial.gerenciamento.service.RawMaterialService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/raw-materials")
public class RawMaterialResource {

    private final RawMaterialService service;

    public RawMaterialResource(RawMaterialService service) {
        this.service = service;
    }

    @GetMapping
    public List<RawMaterialDTO> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public RawMaterialDTO findById(@PathVariable UUID id) {
        return service.findById(id);
    }

    @PostMapping
    public ResponseEntity<RawMaterialDTO> create(@Valid @RequestBody RawMaterialRequest request) {
        return ResponseEntity.status(201).body(service.create(request));
    }

    @PutMapping("/{id}")
    public RawMaterialDTO update(@PathVariable UUID id, @Valid @RequestBody RawMaterialRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
