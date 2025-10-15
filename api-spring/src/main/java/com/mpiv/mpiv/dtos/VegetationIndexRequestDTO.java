package com.mpiv.mpiv.dtos;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

import io.swagger.v3.oas.annotations.media.Schema;

@Data
@Schema(description = "Dados para cadastro ou atualização de um índice de vegetação")
public class VegetationIndexRequestDTO {

    @NotBlank
    @Size(max = 16)
    @Schema(description = "Tipo do índice calculado", example = "NDVI")
    private String indexType;

    @NotNull
    @Positive
    @Schema(description = "Valor numérico do índice", example = "0.67")
    private Double value;

    @NotNull
    @Schema(description = "Data de coleta dos dados utilizados no cálculo", example = "2024-01-19")
    private LocalDate collectionDate;

    @NotNull
    @Schema(description = "Identificador da pastagem analisada", example = "5")
    private Long pastureId;

    @NotNull(message = "Satellite image id is required")
    @Schema(description = "Identificador da imagem de satélite relacionada", example = "12")
    private Long satelliteImageId;
}
