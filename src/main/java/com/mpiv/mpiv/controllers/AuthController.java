package com.mpiv.mpiv.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import org.springframework.web.server.ResponseStatusException;

import com.mpiv.mpiv.dtos.AuthRequestDTO;
import com.mpiv.mpiv.dtos.AuthResponseDTO;
import com.mpiv.mpiv.dtos.FarmerResponseDTO;
import com.mpiv.mpiv.dtos.UserRequestDTO;
import com.mpiv.mpiv.models.User;
import com.mpiv.mpiv.security.JwtService;
import com.mpiv.mpiv.services.UserService;

import jakarta.validation.Valid;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/auth")
@Tag(name = "Autenticação", description = "Endpoints públicos para registro e login")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserService userService;

    public AuthController(AuthenticationManager authenticationManager,
                          JwtService jwtService,
                          UserService userService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.userService = userService;
    }

    @PostMapping("/register")
    @Operation(summary = "Registrar usuário", description = "Cria um novo usuário e produtor associado")
    @ApiResponses({
        @ApiResponse(
            responseCode = "201",
            description = "Usuário registrado",
            content = @Content(schema = @Schema(implementation = FarmerResponseDTO.class))
        ),
        @ApiResponse(responseCode = "400", description = "Dados inválidos")
    })
    public ResponseEntity<FarmerResponseDTO> register(@Valid @RequestBody UserRequestDTO request) {
        FarmerResponseDTO response = userService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    @Operation(summary = "Autenticar usuário", description = "Realiza login e retorna o token JWT")
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Login realizado",
            content = @Content(schema = @Schema(implementation = AuthResponseDTO.class))
        ),
        @ApiResponse(responseCode = "400", description = "Dados inválidos"),
        @ApiResponse(responseCode = "401", description = "Credenciais inválidas")
    })
    public ResponseEntity<AuthResponseDTO> login(@Valid @RequestBody AuthRequestDTO authRequest) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(authRequest.getEmail(), authRequest.getPassword()));

            User user = userService.getEntityByEmail(authentication.getName());
            String token = jwtService.generateToken(user.getEmail());

            AuthResponseDTO response = new AuthResponseDTO();
            response.setToken(token);
            response.setUser(userService.toDto(user));

            return ResponseEntity.ok(response);
        } catch (BadCredentialsException ex) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }
    }

    @GetMapping("/me")
    @Operation(summary = "Detalhes do usuário autenticado", description = "Retorna o produtor associado ao token JWT informado")
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Usuário encontrado",
            content = @Content(schema = @Schema(implementation = FarmerResponseDTO.class))
        ),
        @ApiResponse(responseCode = "401", description = "Não autenticado")
    })
    public ResponseEntity<FarmerResponseDTO> me(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Not authenticated");
        }

        User user = userService.getEntityByEmail(authentication.getName());
        return ResponseEntity.ok(userService.toDto(user));
    }
}
