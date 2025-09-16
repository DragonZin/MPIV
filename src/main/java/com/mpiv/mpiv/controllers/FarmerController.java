package com.mpiv.mpiv.controllers;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.mpiv.mpiv.dtos.FarmerResponseDTO;
import com.mpiv.mpiv.dtos.PageResponse;
import com.mpiv.mpiv.models.Farmer;
import com.mpiv.mpiv.services.FarmerService;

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
    public ResponseEntity<FarmerResponseDTO> create(@RequestBody Farmer farmer) {
        return ResponseEntity.status(201).body(farmerService.save(farmer));
    }

    @PutMapping("/{id}")
    public ResponseEntity<FarmerResponseDTO> update(@PathVariable Long id, @RequestBody Farmer farmer) {
        return ResponseEntity.ok(farmerService.update(id, farmer));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        farmerService.delete(id);
        return ResponseEntity.noContent().build();
    }
}