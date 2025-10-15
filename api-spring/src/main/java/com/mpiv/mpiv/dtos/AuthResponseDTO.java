package com.mpiv.mpiv.dtos;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "Resposta de autenticação com token JWT e usuário")
public class AuthResponseDTO {

    @Schema(description = "Token JWT válido para autenticação", example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
    private String token;

    @Schema(description = "Dados do produtor autenticado")
    private FarmerResponseDTO user;
}
