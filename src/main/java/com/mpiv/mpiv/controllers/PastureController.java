package com.mpiv.mpiv.controllers;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.mpiv.mpiv.dtos.PageResponse;
import com.mpiv.mpiv.dtos.PastureResponseDTO;
import com.mpiv.mpiv.models.Pasture;
import com.mpiv.mpiv.services.PastureService;

@RestController
@RequestMapping("/api/pasture")
public class PastureController {

    private final PastureService pastureService;

    public PastureController(PastureService pastureService) {
        this.pastureService = pastureService;
    }

    @GetMapping
    public ResponseEntity<PageResponse<PastureResponseDTO>> getAll(
        @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.ASC) Pageable pageable
    ) {
        return ResponseEntity.ok(pastureService.findAll(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PastureResponseDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(pastureService.findById(id));
    }

    @PostMapping
    public ResponseEntity<PastureResponseDTO> create(@RequestBody Pasture pasture) {
        return ResponseEntity.status(201).body(pastureService.save(pasture));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PastureResponseDTO> update(@PathVariable Long id, @RequestBody Pasture pasture) {
        return ResponseEntity.ok(pastureService.update(id, pasture));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        pastureService.delete(id);
        return ResponseEntity.noContent().build();
    }
}