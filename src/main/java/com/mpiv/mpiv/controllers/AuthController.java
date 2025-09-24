package com.mpiv.mpiv.controllers;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.Claim;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mpiv.mpiv.dtos.AuthRequestDTO;
import com.mpiv.mpiv.security.CognitoJwtService;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    @Value("${aws.cognito.url}")
    private String cognitoUrl;

    @Value("${aws.cognito.clientId}")
    private String clientId;

    @Value("${aws.cognito.clientSecret}")
    private String clientSecret;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final CognitoJwtService cognitoJwtService;

    public AuthController(CognitoJwtService cognitoJwtService) {
        this.cognitoJwtService = cognitoJwtService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthRequestDTO authRequest) {
        try {
            String secretHash = calculateSecretHash(authRequest.getUsername());

            Map<String, Object> authParams = new HashMap<>();
            authParams.put("USERNAME", authRequest.getUsername());
            authParams.put("PASSWORD", authRequest.getPassword());
            authParams.put("SECRET_HASH", secretHash);

            Map<String, Object> payload = new HashMap<>();
            payload.put("AuthFlow", "USER_PASSWORD_AUTH");
            payload.put("ClientId", clientId);
            payload.put("AuthParameters", authParams);

            HttpHeaders headers = new HttpHeaders();
            headers.set("Content-Type", "application/x-amz-json-1.1");
            headers.set("X-Amz-Target", "AWSCognitoIdentityProviderService.InitiateAuth");

            String body = objectMapper.writeValueAsString(payload);
            HttpEntity<String> request = new HttpEntity<>(body, headers);

            ResponseEntity<String> response = restTemplate.postForEntity(cognitoUrl, request, String.class);
            return ResponseEntity.status(response.getStatusCode()).body(response.getBody());

        } catch (RestClientException e) {
            logger.error("Erro ao chamar o Cognito para login", e);
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body(Map.of("error", "cognito_unavailable", "details", e.getMessage()));
        } catch (Exception e) {
            logger.error("Erro inesperado no login", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/validate")
    public ResponseEntity<Map<String, Object>> validateToken(
            @RequestHeader("Authorization") String authorizationHeader) {
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            String token = authorizationHeader.substring(7);

            try {
                DecodedJWT jwt = cognitoJwtService.validate(token);

                Map<String, Object> response = new HashMap<>();
                response.put("valid", true);
                response.put("claims", extractClaims(jwt));
                response.put("issuer", jwt.getIssuer());
                response.put("expiresAt", jwt.getExpiresAt());
                return ResponseEntity.ok(response);
            } catch (JWTVerificationException e) {
                logger.error("Token JWT do Cognito inválido: {}", e.getMessage());
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("valid", false, "message", "Token inválido"));
            } catch (Exception e) {
                logger.error("Erro ao validar token do Cognito", e);
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body(Map.of("valid", false, "message", "Erro ao validar token"));
            }
        }

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("valid", false, "message", "Token inválido"));
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refreshToken(@RequestBody Map<String, String> payload) {
        String refreshToken = payload.get("refreshToken");
        String username = payload.get("username");

        if (refreshToken == null || refreshToken.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "refresh_token_required"));
        }

        try {
            logger.info("Tentando refresh token: {}", refreshToken);
            logger.info("Usando ClientId: {}", clientId);
            logger.info("Usando ClientSecret: {}", clientSecret);
            logger.info("Usando username: {}", username);
            String secretHash = calculateSecretHash(username);
            logger.info("SecretHash calculado para refresh: {}", secretHash);

            HttpHeaders headers = new HttpHeaders();
            headers.set("Content-Type", "application/x-amz-json-1.1");
            headers.set("X-Amz-Target", "AWSCognitoIdentityProviderService.InitiateAuth");

            Map<String, String> authParams = new HashMap<>();
            authParams.put("REFRESH_TOKEN", refreshToken);
            authParams.put("SECRET_HASH", secretHash);

            Map<String, Object> body = new HashMap<>();
            body.put("AuthFlow", "REFRESH_TOKEN_AUTH");
            body.put("ClientId", clientId);
            body.put("AuthParameters", authParams);

            String jsonBody = objectMapper.writeValueAsString(body);
            HttpEntity<String> request = new HttpEntity<>(jsonBody, headers);

            ResponseEntity<JsonNode> response = restTemplate.exchange(cognitoUrl,
                    HttpMethod.POST,
                    request,
                    JsonNode.class);

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JsonNode authResultNode = response.getBody().get("AuthenticationResult");
                if (authResultNode != null && authResultNode.has("IdToken") && authResultNode.has("AccessToken")) {
                    Map<String, String> refreshedTokens = new HashMap<>();
                    refreshedTokens.put("idToken", authResultNode.get("IdToken").asText());
                    refreshedTokens.put("accessToken", authResultNode.get("AccessToken").asText());
                    return ResponseEntity.ok(refreshedTokens);
                } else {
                    logger.error("Resposta de refresh token inesperada: {}", response.getBody());
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                            .body(Map.of("error", "invalid_refresh_token_response"));
                }
            } else {
                logger.error("Erro ao renovar token. Status: {}, Corpo: {}", response.getStatusCode(),
                        response.getBody());
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "invalid_refresh_token"));
            }

        } catch (RestClientException e) {
            logger.error("Erro ao chamar o Cognito para refresh", e);
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body(Map.of("error", "cognito_unavailable", "details", e.getMessage()));
        } catch (Exception e) {
            logger.error("Erro ao processar a renovação do token", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "refresh_token_processing_error", "details", e.getMessage()));
        }
    }

    private Map<String, Object> extractClaims(DecodedJWT jwt) {
        Map<String, Object> claims = new HashMap<>();
        jwt.getClaims().forEach((key, claim) -> claims.put(key, decodeClaim(claim)));
        return claims;
    }

    private Object decodeClaim(Claim claim) {
        if (claim == null || claim.isNull()) {
            return null;
        }

        try {
            Boolean booleanValue = claim.asBoolean();
            if (booleanValue != null) {
                return booleanValue;
            }
        } catch (Exception ignored) {
        }

        try {
            Long longValue = claim.asLong();
            if (longValue != null) {
                return longValue;
            }
        } catch (Exception ignored) {
        }

        try {
            Double doubleValue = claim.asDouble();
            if (doubleValue != null) {
                return doubleValue;
            }
        } catch (Exception ignored) {
        }

        try {
            Date dateValue = claim.asDate();
            if (dateValue != null) {
                return dateValue.toInstant().toString();
            }
        } catch (Exception ignored) {
        }

        try {
            String stringValue = claim.asString();
            if (stringValue != null) {
                return stringValue;
            }
        } catch (Exception ignored) {
        }

        try {
            Map<String, Object> mapValue = claim.asMap();
            if (mapValue != null && !mapValue.isEmpty()) {
                return mapValue;
            }
        } catch (Exception ignored) {
        }

        try {
            List<String> stringList = claim.asList(String.class);
            if (stringList != null) {
                return stringList;
            }
        } catch (Exception ignored) {
        }

        try {
            List<Long> longList = claim.asList(Long.class);
            if (longList != null) {
                return longList;
            }
        } catch (Exception ignored) {
        }

        return claim.toString();
    }

    private String calculateSecretHash(String input) throws Exception {
        String message = input + clientId;
        Mac mac = Mac.getInstance("HmacSHA256");
        SecretKeySpec secretKey = new SecretKeySpec(clientSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        mac.init(secretKey);
        byte[] rawHmac = mac.doFinal(message.getBytes(StandardCharsets.UTF_8));
        return Base64.getEncoder().encodeToString(rawHmac);
    }

}
