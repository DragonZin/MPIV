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
import com.mpiv.mpiv.dtos.VegetationIndexRequestDTO;
import com.mpiv.mpiv.dtos.VegetationIndexResponseDTO;
import com.mpiv.mpiv.services.VegetationIndexService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/vegetation-index")
@Tag(name = "Índices de Vegetação", description = "Endpoints para gestão de índices de vegetação")
public class VegetationIndexController {

    private final VegetationIndexService vegetationIndexService;

    public VegetationIndexController(VegetationIndexService vegetationIndexService) {
        this.vegetationIndexService = vegetationIndexService;
    }

    @GetMapping
    @Operation(summary = "Listar índices de vegetação", description = "Retorna índices de vegetação em formato paginado")
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Índices retornados com sucesso",
            content = @Content(schema = @Schema(implementation = PageResponse.class))
        ),
        @ApiResponse(responseCode = "401", description = "Não autorizado")
    })
    public ResponseEntity<PageResponse<VegetationIndexResponseDTO>> getAll(
        @PageableDefault(size = 20, sort = "collectionDate", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return ResponseEntity.ok(vegetationIndexService.findAll(pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar índice por ID", description = "Recupera um índice de vegetação pelo identificador")
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Índice encontrado",
            content = @Content(schema = @Schema(implementation = VegetationIndexResponseDTO.class))
        ),
        @ApiResponse(responseCode = "401", description = "Não autorizado"),
        @ApiResponse(responseCode = "404", description = "Índice não encontrado")
    })
    public ResponseEntity<VegetationIndexResponseDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(vegetationIndexService.findById(id));
    }

    @PostMapping
    @Operation(summary = "Criar índice de vegetação", description = "Registra um novo índice de vegetação")
    @ApiResponses({
        @ApiResponse(
            responseCode = "201",
            description = "Índice criado",
            content = @Content(schema = @Schema(implementation = VegetationIndexResponseDTO.class))
        ),
        @ApiResponse(responseCode = "400", description = "Dados inválidos"),
        @ApiResponse(responseCode = "401", description = "Não autorizado")
    })
    public ResponseEntity<VegetationIndexResponseDTO> create(@Valid @RequestBody VegetationIndexRequestDTO request) {
        return ResponseEntity.status(201).body(vegetationIndexService.save(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar índice", description = "Atualiza os dados de um índice de vegetação existente")
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Índice atualizado",
            content = @Content(schema = @Schema(implementation = VegetationIndexResponseDTO.class))
        ),
        @ApiResponse(responseCode = "400", description = "Dados inválidos"),
        @ApiResponse(responseCode = "401", description = "Não autorizado"),
        @ApiResponse(responseCode = "404", description = "Índice não encontrado")
    })
    public ResponseEntity<VegetationIndexResponseDTO> update(
        @PathVariable Long id,
        @Valid @RequestBody VegetationIndexRequestDTO request
    ) {
        return ResponseEntity.ok(vegetationIndexService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remover índice", description = "Exclui um índice de vegetação pelo identificador")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Índice removido"),
        @ApiResponse(responseCode = "401", description = "Não autorizado"),
        @ApiResponse(responseCode = "404", description = "Índice não encontrado")
    })
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        vegetationIndexService.delete(id);
        return ResponseEntity.noContent().build();
    }
}