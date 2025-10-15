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

import com.mpiv.mpiv.dtos.FarmerRequestDTO;
import com.mpiv.mpiv.dtos.FarmerResponseDTO;
import com.mpiv.mpiv.dtos.PageResponse;
import com.mpiv.mpiv.services.FarmerService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/farmer")
@Tag(name = "Produtores", description = "Endpoints para gestão de produtores rurais")
public class FarmerController {

    private final FarmerService farmerService;

    public FarmerController(FarmerService farmerService) {
        this.farmerService = farmerService;
    }

    @GetMapping
    @Operation(summary = "Listar produtores", description = "Retorna uma lista paginada de produtores cadastrados")
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Produtores retornados com sucesso",
            content = @Content(schema = @Schema(implementation = PageResponse.class))
        ),
        @ApiResponse(responseCode = "401", description = "Não autorizado")
    })
    public ResponseEntity<PageResponse<FarmerResponseDTO>> getAll(
        @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.ASC) Pageable pageable
    ) {
        return ResponseEntity.ok(farmerService.findAll(pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar produtor por ID", description = "Recupera um produtor específico pelo identificador")
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Produtor encontrado",
            content = @Content(schema = @Schema(implementation = FarmerResponseDTO.class))
        ),
        @ApiResponse(responseCode = "401", description = "Não autorizado"),
        @ApiResponse(responseCode = "404", description = "Produtor não encontrado")
    })
    public ResponseEntity<FarmerResponseDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(farmerService.findById(id));
    }

    @PostMapping
    @Operation(summary = "Criar produtor", description = "Registra um novo produtor")
    @ApiResponses({
        @ApiResponse(
            responseCode = "201",
            description = "Produtor criado",
            content = @Content(schema = @Schema(implementation = FarmerResponseDTO.class))
        ),
        @ApiResponse(responseCode = "400", description = "Dados inválidos"),
        @ApiResponse(responseCode = "401", description = "Não autorizado")
    })
    public ResponseEntity<FarmerResponseDTO> create(@Valid @RequestBody FarmerRequestDTO request) {
        return ResponseEntity.status(201).body(farmerService.save(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar produtor", description = "Atualiza os dados de um produtor existente")
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Produtor atualizado",
            content = @Content(schema = @Schema(implementation = FarmerResponseDTO.class))
        ),
        @ApiResponse(responseCode = "400", description = "Dados inválidos"),
        @ApiResponse(responseCode = "401", description = "Não autorizado"),
        @ApiResponse(responseCode = "404", description = "Produtor não encontrado")
    })
    public ResponseEntity<FarmerResponseDTO> update(
        @PathVariable Long id,
        @Valid @RequestBody FarmerRequestDTO request
    ) {
        return ResponseEntity.ok(farmerService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remover produtor", description = "Exclui um produtor pelo identificador")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Produtor removido"),
        @ApiResponse(responseCode = "401", description = "Não autorizado"),
        @ApiResponse(responseCode = "404", description = "Produtor não encontrado")
    })
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        farmerService.delete(id);
        return ResponseEntity.noContent().build();
    }
}