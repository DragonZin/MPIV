package com.mpiv.mpiv.controllers;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.mpiv.mpiv.dtos.PageResponse;
import com.mpiv.mpiv.dtos.SatelliteImageResponseDTO;
import com.mpiv.mpiv.models.SatelliteImage;
import com.mpiv.mpiv.services.SatelliteImageService;

@RestController
@RequestMapping("/api/satellite-image")
public class SatelliteImageController {

    private final SatelliteImageService satelliteImageService;

    public SatelliteImageController(SatelliteImageService satelliteImageService) {
        this.satelliteImageService = satelliteImageService;
    }

    @GetMapping
    public ResponseEntity<PageResponse<SatelliteImageResponseDTO>> getAll(
        @PageableDefault(size = 20, sort = "captureDate", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return ResponseEntity.ok(satelliteImageService.findAll(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SatelliteImageResponseDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(satelliteImageService.findById(id));
    }

    @PostMapping
    public ResponseEntity<SatelliteImageResponseDTO> create(@RequestBody SatelliteImage satelliteImage) {
        return ResponseEntity.status(201).body(satelliteImageService.save(satelliteImage));
    }

    @PutMapping("/{id}")
    public ResponseEntity<SatelliteImageResponseDTO> update(
        @PathVariable Long id,
        @RequestBody SatelliteImage satelliteImage
    ) {
        return ResponseEntity.ok(satelliteImageService.update(id, satelliteImage));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        satelliteImageService.delete(id);
        return ResponseEntity.noContent().build();
    }
}