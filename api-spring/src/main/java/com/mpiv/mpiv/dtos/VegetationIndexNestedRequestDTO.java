package com.mpiv.mpiv.dtos;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

import io.swagger.v3.oas.annotations.media.Schema;

@Data
@Schema(description = "Índice de vegetação informado junto ao cadastro de uma imagem de satélite")
public class VegetationIndexNestedRequestDTO {

    @NotBlank
    @Size(max = 16)
    @Schema(description = "Tipo do índice calculado", example = "NDVI")
    private String indexType;

    @NotNull
    @Positive
    @Schema(description = "Valor numérico do índice", example = "0.72")
    private Double value;

    @NotNull
    @Schema(description = "Data de referência do índice", example = "2024-01-19")
    private LocalDate collectionDate;

    @NotNull
    @Schema(description = "Identificador da pastagem", example = "5")
    private Long pastureId;
}
