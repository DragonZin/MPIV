package com.mpiv.mpiv.dtos;

import java.time.LocalDateTime;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;

@Data
@Schema(description = "Dados para cadastro ou atualização de imagens de satélite")
public class SatelliteImageRequestDTO {

    @NotBlank
    @Size(max = 80)
    @Schema(description = "Nome do satélite responsável pela captura", example = "Landsat 8")
    private String satellite;

    @NotNull
    @Schema(description = "Data e hora de captura da imagem", example = "2024-01-20T14:30:00")
    private LocalDateTime captureDate;

    @Size(max = 40)
    @Schema(description = "Resolução espacial da imagem", example = "10m")
    private String resolution;

    @Size(max = 500)
    @Schema(description = "URL para download ou visualização da imagem", example = "https://cdn.exemplo.com/imagens/123.png")
    private String fileUrl;

    @DecimalMin(value = "-90.0")
    @DecimalMax(value = "90.0")
    @Schema(description = "Latitude central da área capturada", example = "-15.793889")
    private Double latitude;

    @DecimalMin(value = "-180.0")
    @DecimalMax(value = "180.0")
    @Schema(description = "Longitude central da área capturada", example = "-47.882778")
    private Double longitude;

    @ArraySchema(schema = @Schema(implementation = VegetationIndexNestedRequestDTO.class),
        description = "Índices de vegetação calculados a partir da imagem")
    private List<@Valid VegetationIndexNestedRequestDTO> vegetationIndices;
}
