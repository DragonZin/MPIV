package com.mpiv.mpiv.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import com.mpiv.mpiv.dtos.FarmerResponseDTO;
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
    public ResponseEntity<List<FarmerResponseDTO>> getAll() {
        return ResponseEntity.ok(farmerService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<FarmerResponseDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(farmerService.findById(id));
    }

    @PostMapping
    public ResponseEntity<FarmerResponseDTO> create(@Validated @RequestBody Farmer farmer) {
        return new ResponseEntity<>(farmerService.save(farmer), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<FarmerResponseDTO> update(
            @PathVariable Long id,
            @Validated @RequestBody Farmer farmer) {
        return ResponseEntity.ok(farmerService.update(id, farmer));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        farmerService.delete(id);
        return ResponseEntity.noContent().build();
    }
}