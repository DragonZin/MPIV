package com.mpiv.mpiv.controllers;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import com.mpiv.mpiv.dtos.PageResponse;
import com.mpiv.mpiv.dtos.PastureRequestDTO;
import com.mpiv.mpiv.dtos.PastureResponseDTO;
import com.mpiv.mpiv.services.PastureService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/pasture")
@Tag(name = "Pastos", description = "Operações de cadastro, consulta e manutenção de pastos")
public class PastureController {

    private final PastureService pastureService;

    public PastureController(PastureService pastureService) {
        this.pastureService = pastureService;
    }

    @GetMapping
    @Operation(
        summary = "Listar pastos",
        description = "Retorna uma página com todos os pastos cadastrados ordenados pelo identificador."
    )
    @ApiResponses(
        @ApiResponse(
            responseCode = "200",
            description = "Pastos listados com sucesso",
            content = @Content(mediaType = "application/json")
        )
    )
    public ResponseEntity<PageResponse<PastureResponseDTO>> getAll(
        @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.ASC) Pageable pageable
    ) {
        return ResponseEntity.ok(pastureService.findAll(pageable));
    }

    @GetMapping("/{id}")
    @Operation(
        summary = "Buscar pasto por identificador",
        description = "Recupera as informações completas de um pasto a partir do seu ID."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Pasto encontrado",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = PastureResponseDTO.class)
            )
        ),
        @ApiResponse(responseCode = "404", description = "Pasto não encontrado", content = @Content)
    })
    public ResponseEntity<PastureResponseDTO> getById(
        @Parameter(description = "Identificador único do pasto", example = "1") @PathVariable Long id
    ) {
        return ResponseEntity.ok(pastureService.findById(id));
    }

    @PostMapping
    @Operation(
        summary = "Cadastrar um novo pasto",
        description = "Cria um novo registro de pasto com base nos dados informados."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "201",
            description = "Pasto criado com sucesso",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = PastureResponseDTO.class)
            )
        ),
        @ApiResponse(responseCode = "400", description = "Requisição inválida", content = @Content)
    })
    public ResponseEntity<PastureResponseDTO> create(@Valid @RequestBody PastureRequestDTO request) {
        return ResponseEntity.status(201).body(pastureService.save(request));
    }

    @PutMapping("/{id}")
    @Operation(
        summary = "Atualizar um pasto",
        description = "Altera os dados de um pasto existente usando as informações fornecidas."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Pasto atualizado",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = PastureResponseDTO.class)
            )
        ),
        @ApiResponse(responseCode = "400", description = "Requisição inválida", content = @Content),
        @ApiResponse(responseCode = "404", description = "Pasto não encontrado", content = @Content)
    })
    public ResponseEntity<PastureResponseDTO> update(
        @Parameter(description = "Identificador único do pasto", example = "1") @PathVariable Long id,
        @Valid @RequestBody PastureRequestDTO request
    ) {
        return ResponseEntity.ok(pastureService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(
        summary = "Remover um pasto",
        description = "Exclui um pasto cadastrado a partir do seu identificador."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Pasto removido com sucesso"),
        @ApiResponse(responseCode = "404", description = "Pasto não encontrado", content = @Content)
    })
    public ResponseEntity<Void> delete(
        @Parameter(description = "Identificador único do pasto", example = "1") @PathVariable Long id
    ) {
        pastureService.delete(id);
        return ResponseEntity.noContent().build();
    }
}