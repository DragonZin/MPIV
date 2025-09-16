package com.mpiv.mpiv.controllers;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import com.mpiv.mpiv.models.SatelliteImage;
import com.mpiv.mpiv.services.SatelliteImageService;

@RestController
@RequestMapping("/api/satellite-images")
public class SatelliteImageController {

    private final SatelliteImageService satelliteImageService;

    public SatelliteImageController(SatelliteImageService satelliteImageService) {
        this.satelliteImageService = satelliteImageService;
    }

    @GetMapping
    public ResponseEntity<Page<SatelliteImage>> getAll(Pageable pageable) {
        return ResponseEntity.ok(satelliteImageService.findAll(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SatelliteImage> getById(@PathVariable Long id) {
        return ResponseEntity.ok(satelliteImageService.findById(id));
    }

    @PostMapping
    public ResponseEntity<SatelliteImage> create(@Validated @RequestBody SatelliteImage satelliteImage) {
        return new ResponseEntity<>(satelliteImageService.save(satelliteImage), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<SatelliteImage> update(
            @PathVariable Long id,
            @Validated @RequestBody SatelliteImage satelliteImage) {
        return ResponseEntity.ok(satelliteImageService.update(id, satelliteImage));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        satelliteImageService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
