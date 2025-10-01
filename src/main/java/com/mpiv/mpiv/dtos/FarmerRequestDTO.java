package com.mpiv.mpiv.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import io.swagger.v3.oas.annotations.media.Schema;

@Data
@Schema(description = "Dados necessários para cadastrar ou atualizar um produtor")
public class FarmerRequestDTO {

    @NotBlank
    @Size(max = 120)
    @Schema(description = "Nome do produtor", example = "Maria Silva")
    private String name;

    @Size(max = 32)
    @Schema(description = "Documento do produtor (CPF/CNPJ)", example = "12345678900")
    private String taxId;
}
