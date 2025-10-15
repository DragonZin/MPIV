package com.mpiv.mpiv.dtos;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "Resumo de pastagem associado a outro recurso")
public class PastureSummaryDTO {

    @Schema(description = "Identificador da pastagem", example = "10")
    private Long id;

    @Schema(description = "Nome da pastagem", example = "Pastagem Norte")
    private String name;
}
