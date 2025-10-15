package com.mpiv.mpiv.dtos;

import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "Dados retornados de uma imagem de satélite")
public class SatelliteImageResponseDTO extends BaseResponseDTO {

    @Schema(description = "Nome do satélite responsável", example = "Landsat 8")
    private String satellite;

    @Schema(description = "Data e hora da captura", example = "2024-01-20T14:30:00")
    private LocalDateTime captureDate;

    @Schema(description = "Endereço da imagem processada", example = "https://cdn.exemplo.com/imagens/123.png")
    private String imageUrl;

    @Schema(description = "Pastagem relacionada à imagem")
    private PastureSummaryDTO pasture;
}
