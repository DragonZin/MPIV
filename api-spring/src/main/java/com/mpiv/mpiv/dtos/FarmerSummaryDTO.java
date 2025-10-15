package com.mpiv.mpiv.dtos;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "Resumo de produtor associado a outro recurso")
public class FarmerSummaryDTO {

    @Schema(description = "Identificador do produtor", example = "1")
    private Long id;

    @Schema(description = "Nome do produtor", example = "João Pereira")
    private String name;
}
