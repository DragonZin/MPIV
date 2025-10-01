package com.mpiv.mpiv.dtos;

import java.util.List;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "Dados detalhados de um produtor")
public class FarmerResponseDTO extends BaseResponseDTO {

    @Schema(description = "Nome do produtor", example = "Maria Silva")
    private String name;

    @Schema(description = "Documento do produtor (CPF/CNPJ)", example = "12345678900")
    private String taxId;

    @Schema(description = "E-mail cadastrado para o produtor", example = "maria@exemplo.com")
    private String email;

    @ArraySchema(schema = @Schema(implementation = PastureResponseDTO.class),
        description = "Lista de pastagens associadas ao produtor")
    private List<PastureResponseDTO> pastures;
}
