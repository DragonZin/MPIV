package com.mpiv.mpiv.controllers;

import java.time.LocalDate;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.mpiv.mpiv.models.VegetationIndex;
import com.mpiv.mpiv.services.VegetationIndexService;

@RestController
@RequestMapping("/api/vegetation-indices")
@Validated
public class VegetationIndexController {

    private final VegetationIndexService service;

    public VegetationIndexController(VegetationIndexService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<Page<VegetationIndex>> list(
            @RequestParam(required = false) Long pastureId,
            @RequestParam(required = false) Long satelliteImageId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) String indexType,
            Pageable pageable) {
        Page<VegetationIndex> page =
                service.list(pageable, pastureId, satelliteImageId, startDate, endDate, indexType);
        return ResponseEntity.ok(page);
    }

    @GetMapping("/{id}")
    public ResponseEntity<VegetationIndex> get(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @PostMapping
    public ResponseEntity<VegetationIndex> create(@Validated @RequestBody VegetationIndex body) {
        VegetationIndex created = service.create(body);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<VegetationIndex> update(
            @PathVariable Long id, @Validated @RequestBody VegetationIndex body) {
        return ResponseEntity.ok(service.update(id, body));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
