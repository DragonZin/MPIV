package com.mpiv.mpiv.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

import io.swagger.v3.oas.annotations.media.Schema;

@Data
@Schema(description = "Dados necessários para cadastrar ou atualizar uma pastagem")
public class PastureRequestDTO {

    @NotBlank
    @Size(max = 120)
    @Schema(description = "Nome identificador da pastagem", example = "Pastagem Norte")
    private String name;

    @Positive
    @Schema(description = "Área total em hectares", example = "45.5")
    private Double areaHectares;

    @Size(max = 255)
    @Schema(description = "Descrição opcional da localização", example = "Fazenda Boa Vista - Lote 3")
    private String location;

    @NotNull
    @Schema(description = "Identificador do produtor responsável", example = "2")
    private Long farmerId;
}
