package com.mpiv.mpiv.controllers;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

import com.mpiv.mpiv.dtos.PageResponse;
import com.mpiv.mpiv.dtos.SatelliteImageRequestDTO;
import com.mpiv.mpiv.dtos.SatelliteImageResponseDTO;
import com.mpiv.mpiv.services.SatelliteImageService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/satellite-image")
@Tag(name = "Imagens de Satélite", description = "Endpoints para gestão de imagens de satélite")
public class SatelliteImageController {

    private final SatelliteImageService satelliteImageService;

    public SatelliteImageController(SatelliteImageService satelliteImageService) {
        this.satelliteImageService = satelliteImageService;
    }

    @GetMapping
    @Operation(summary = "Listar imagens de satélite", description = "Retorna imagens de satélite em formato paginado")
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Imagens retornadas com sucesso",
            content = @Content(schema = @Schema(implementation = PageResponse.class))
        ),
        @ApiResponse(responseCode = "401", description = "Não autorizado")
    })
    public ResponseEntity<PageResponse<SatelliteImageResponseDTO>> getAll(
        @PageableDefault(size = 20, sort = "captureDate", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return ResponseEntity.ok(satelliteImageService.findAll(pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar imagem por ID", description = "Recupera uma imagem de satélite pelo identificador")
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Imagem encontrada",
            content = @Content(schema = @Schema(implementation = SatelliteImageResponseDTO.class))
        ),
        @ApiResponse(responseCode = "401", description = "Não autorizado"),
        @ApiResponse(responseCode = "404", description = "Imagem não encontrada")
    })
    public ResponseEntity<SatelliteImageResponseDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(satelliteImageService.findById(id));
    }

    @PostMapping
    @Operation(summary = "Cadastrar imagem", description = "Registra uma nova imagem de satélite")
    @ApiResponses({
        @ApiResponse(
            responseCode = "201",
            description = "Imagem criada",
            content = @Content(schema = @Schema(implementation = SatelliteImageResponseDTO.class))
        ),
        @ApiResponse(responseCode = "400", description = "Dados inválidos"),
        @ApiResponse(responseCode = "401", description = "Não autorizado")
    })
    public ResponseEntity<SatelliteImageResponseDTO> create(@Valid @RequestBody SatelliteImageRequestDTO request) {
        return ResponseEntity.status(201).body(satelliteImageService.save(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar imagem", description = "Atualiza os dados de uma imagem de satélite existente")
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Imagem atualizada",
            content = @Content(schema = @Schema(implementation = SatelliteImageResponseDTO.class))
        ),
        @ApiResponse(responseCode = "400", description = "Dados inválidos"),
        @ApiResponse(responseCode = "401", description = "Não autorizado"),
        @ApiResponse(responseCode = "404", description = "Imagem não encontrada")
    })
    public ResponseEntity<SatelliteImageResponseDTO> update(
        @PathVariable Long id,
        @Valid @RequestBody SatelliteImageRequestDTO request
    ) {
        return ResponseEntity.ok(satelliteImageService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remover imagem", description = "Exclui uma imagem de satélite pelo identificador")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Imagem removida"),
        @ApiResponse(responseCode = "401", description = "Não autorizado"),
        @ApiResponse(responseCode = "404", description = "Imagem não encontrada")
    })
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        satelliteImageService.delete(id);
        return ResponseEntity.noContent().build();
    }
}