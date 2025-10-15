package com.mpiv.mpiv.dtos;

import java.time.LocalDate;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "Dados retornados de um índice de vegetação")
public class VegetationIndexResponseDTO extends BaseResponseDTO {

    @Schema(description = "Tipo do índice calculado", example = "NDVI")
    private String indexType;

    @Schema(description = "Valor numérico do índice", example = "0.67")
    private Double value;

    @Schema(description = "Data em que o índice foi calculado", example = "2024-01-19")
    private LocalDate calculationDate;

    @Schema(description = "Pastagem à qual o índice pertence")
    private PastureSummaryDTO pasture;
}
