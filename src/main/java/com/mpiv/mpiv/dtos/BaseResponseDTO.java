package com.mpiv.mpiv.dtos;

import java.time.Instant;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "Metadados comuns presentes em respostas da API")
public abstract class BaseResponseDTO {

    @Schema(description = "Identificador único do recurso", example = "1")
    private Long id;

    @Schema(description = "Data e hora de criação do recurso", example = "2024-01-15T10:15:30Z")
    private Instant createdAt;

    @Schema(description = "Data e hora da última atualização do recurso", example = "2024-02-01T12:00:00Z")
    private Instant updatedAt;
}