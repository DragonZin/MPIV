package com.mpiv.mpiv.controllers;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.mpiv.mpiv.dtos.FarmerRequestDTO;
import com.mpiv.mpiv.dtos.FarmerResponseDTO;
import com.mpiv.mpiv.dtos.PageResponse;
import com.mpiv.mpiv.services.FarmerService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/farmer")
public class FarmerController {

    private final FarmerService farmerService;

    public FarmerController(FarmerService farmerService) {
        this.farmerService = farmerService;
    }

    @GetMapping
    public ResponseEntity<PageResponse<FarmerResponseDTO>> getAll(
        @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.ASC) Pageable pageable
    ) {
        return ResponseEntity.ok(farmerService.findAll(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<FarmerResponseDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(farmerService.findById(id));
    }

    @PostMapping
    public ResponseEntity<FarmerResponseDTO> create(@Valid @RequestBody FarmerRequestDTO request) {
        return ResponseEntity.status(201).body(farmerService.save(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<FarmerResponseDTO> update(
        @PathVariable Long id,
        @Valid @RequestBody FarmerRequestDTO request
    ) {
        return ResponseEntity.ok(farmerService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        farmerService.delete(id);
        return ResponseEntity.noContent().build();
    }
}