package com.mpiv.mpiv.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import io.swagger.v3.oas.annotations.media.Schema;

@Data
@Schema(description = "Dados utilizados para registrar um novo usuário/produtor")
public class UserRequestDTO {

    @NotBlank
    @Size(max = 120)
    @Schema(description = "Nome completo do usuário", example = "Maria Silva")
    private String name;

    @Size(max = 32)
    @Schema(description = "Documento do usuário (CPF/CNPJ)", example = "12345678900")
    private String taxId;

    @NotBlank
    @Email
    @Size(max = 120)
    @Schema(description = "E-mail de acesso", example = "maria@exemplo.com")
    private String email;

    @NotBlank
    @Size(min = 6, max = 255)
    @Schema(description = "Senha para autenticação", example = "senhaSegura123", format = "password")
    private String password;
}
