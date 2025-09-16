package com.mpiv.mpiv.controllers;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.mpiv.mpiv.dtos.PageResponse;
import com.mpiv.mpiv.dtos.VegetationIndexResponseDTO;
import com.mpiv.mpiv.models.VegetationIndex;
import com.mpiv.mpiv.services.VegetationIndexService;

@RestController
@RequestMapping("/api/vegetation-index")
public class VegetationIndexController {

    private final VegetationIndexService vegetationIndexService;

    public VegetationIndexController(VegetationIndexService vegetationIndexService) {
        this.vegetationIndexService = vegetationIndexService;
    }

    @GetMapping
    public ResponseEntity<PageResponse<VegetationIndexResponseDTO>> getAll(
        @PageableDefault(size = 20, sort = "collectionDate", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return ResponseEntity.ok(vegetationIndexService.findAll(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<VegetationIndexResponseDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(vegetationIndexService.findById(id));
    }

    @PostMapping
    public ResponseEntity<VegetationIndexResponseDTO> create(@RequestBody VegetationIndex vegetationIndex) {
        return ResponseEntity.status(201).body(vegetationIndexService.save(vegetationIndex));
    }

    @PutMapping("/{id}")
    public ResponseEntity<VegetationIndexResponseDTO> update(
        @PathVariable Long id,
        @RequestBody VegetationIndex vegetationIndex
    ) {
        return ResponseEntity.ok(vegetationIndexService.update(id, vegetationIndex));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        vegetationIndexService.delete(id);
        return ResponseEntity.noContent().build();
    }
}