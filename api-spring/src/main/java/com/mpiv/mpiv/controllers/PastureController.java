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
import com.mpiv.mpiv.dtos.PastureRequestDTO;
import com.mpiv.mpiv.dtos.PastureResponseDTO;
import com.mpiv.mpiv.services.PastureService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/pasture")
@Tag(name = "Pastagens", description = "Endpoints para gestão de pastagens")
public class PastureController {

    private final PastureService pastureService;

    public PastureController(PastureService pastureService) {
        this.pastureService = pastureService;
    }

    @GetMapping
    @Operation(
        summary = "Listar pastagens",
        description = "Retorna uma lista paginada de pastagens cadastradas"
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Pastagens retornadas com sucesso",
            content = @Content(schema = @Schema(implementation = PageResponse.class))
        ),
        @ApiResponse(responseCode = "401", description = "Não autorizado")
    })
    public ResponseEntity<PageResponse<PastureResponseDTO>> getAll(
        @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.ASC) Pageable pageable
    ) {
        return ResponseEntity.ok(pastureService.findAll(pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar pastagem por ID", description = "Recupera uma pastagem específica pelo identificador")
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Pastagem encontrada",
            content = @Content(schema = @Schema(implementation = PastureResponseDTO.class))
        ),
        @ApiResponse(responseCode = "401", description = "Não autorizado"),
        @ApiResponse(responseCode = "404", description = "Pastagem não encontrada")
    })
    public ResponseEntity<PastureResponseDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(pastureService.findById(id));
    }

    @PostMapping
    @Operation(summary = "Criar pastagem", description = "Registra uma nova pastagem")
    @ApiResponses({
        @ApiResponse(
            responseCode = "201",
            description = "Pastagem criada",
            content = @Content(schema = @Schema(implementation = PastureResponseDTO.class))
        ),
        @ApiResponse(responseCode = "400", description = "Dados inválidos"),
        @ApiResponse(responseCode = "401", description = "Não autorizado")
    })
    public ResponseEntity<PastureResponseDTO> create(@Valid @RequestBody PastureRequestDTO request) {
        return ResponseEntity.status(201).body(pastureService.save(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar pastagem", description = "Atualiza os dados de uma pastagem existente")
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Pastagem atualizada",
            content = @Content(schema = @Schema(implementation = PastureResponseDTO.class))
        ),
        @ApiResponse(responseCode = "400", description = "Dados inválidos"),
        @ApiResponse(responseCode = "401", description = "Não autorizado"),
        @ApiResponse(responseCode = "404", description = "Pastagem não encontrada")
    })
    public ResponseEntity<PastureResponseDTO> update(
        @PathVariable Long id,
        @Valid @RequestBody PastureRequestDTO request
    ) {
        return ResponseEntity.ok(pastureService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remover pastagem", description = "Exclui uma pastagem pelo identificador")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Pastagem removida"),
        @ApiResponse(responseCode = "401", description = "Não autorizado"),
        @ApiResponse(responseCode = "404", description = "Pastagem não encontrada")
    })
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        pastureService.delete(id);
        return ResponseEntity.noContent().build();
    }
}