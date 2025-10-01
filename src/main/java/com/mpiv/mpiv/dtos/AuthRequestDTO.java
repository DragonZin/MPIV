package com.mpiv.mpiv.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import io.swagger.v3.oas.annotations.media.Schema;

@Getter
@Setter
@Schema(description = "Dados de autenticação do usuário")
public class AuthRequestDTO {

    @NotBlank
    @Email
    @Schema(description = "E-mail do usuário", example = "usuario@exemplo.com")
    private String email;

    @NotBlank
    @Schema(description = "Senha do usuário", example = "senhaSegura123", format = "password")
    private String password;
}
