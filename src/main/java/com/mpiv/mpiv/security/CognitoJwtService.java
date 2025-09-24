package com.mpiv.mpiv.security;

import java.math.BigInteger;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.RSAPublicKeySpec;
import java.util.Base64;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTDecodeException;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.fasterxml.jackson.databind.JsonNode;

/**
 * Serviço responsável por validar tokens emitidos pelo Cognito.
 */
@Service
public class CognitoJwtService {

    private static final Logger logger = LoggerFactory.getLogger(CognitoJwtService.class);

    private final String userPoolId;
    private final String cognitoUrl;
    private final String clientId;
    private final RestTemplate restTemplate = new RestTemplate();
    private final Map<String, RSAPublicKey> publicKeyCache = new ConcurrentHashMap<>();

    public CognitoJwtService(@Value("${aws.cognito.userPoolId}") String userPoolId,
            @Value("${aws.cognito.url}") String cognitoUrl,
            @Value("${aws.cognito.clientId}") String clientId) {
        this.userPoolId = userPoolId;
        this.cognitoUrl = cognitoUrl;
        this.clientId = clientId;
    }

    /**
     * Valida um token JWT emitido pelo Cognito e retorna a versão decodificada
     * quando ele for válido.
     *
     * @param token token JWT enviado pelo cliente
     * @return token decodificado e validado
     */
    public DecodedJWT validate(String token) {
        if (token == null || token.isBlank()) {
            throw new JWTVerificationException("Token de autenticação ausente ou vazio");
        }

        DecodedJWT decodedJWT;
        try {
            decodedJWT = JWT.decode(token);
        } catch (JWTDecodeException ex) {
            logger.error("Falha ao decodificar token JWT do Cognito", ex);
            throw new JWTVerificationException("Token JWT do Cognito inválido");
        }

        RSAPublicKey publicKey = getPublicKey(decodedJWT.getKeyId());
        Algorithm algorithm = Algorithm.RSA256(publicKey, null);

        JWTVerifier verifier = JWT.require(algorithm)
                .withIssuer(buildIssuer())
                .build();

        DecodedJWT verifiedJwt = verifier.verify(token);
        validateClient(verifiedJwt);
        return verifiedJwt;
    }

    private void validateClient(DecodedJWT jwt) {
        String tokenUse = jwt.getClaim("token_use").asString();

        if ("id".equals(tokenUse)) {
            if (clientId != null && !clientId.isBlank() && (jwt.getAudience() == null || !jwt.getAudience().contains(clientId))) {
                throw new JWTVerificationException("Token do Cognito emitido para outro cliente");
            }
        } else if ("access".equals(tokenUse)) {
            String clientIdClaim = jwt.getClaim("client_id").asString();
            if (clientId != null && !clientId.isBlank() && clientIdClaim != null && !clientId.equals(clientIdClaim)) {
                throw new JWTVerificationException("Token de acesso do Cognito emitido para outro cliente");
            }
        } else if (tokenUse != null && !tokenUse.isBlank()) {
            logger.warn("Token recebido com token_use desconhecido: {}", tokenUse);
        }
    }

    private RSAPublicKey getPublicKey(String keyId) {
        if (keyId == null || keyId.isBlank()) {
            throw new JWTVerificationException("Token do Cognito sem identificador de chave (kid)");
        }

        RSAPublicKey cachedKey = publicKeyCache.get(keyId);
        if (cachedKey != null) {
            return cachedKey;
        }

        try {
            RSAPublicKey resolvedKey = fetchPublicKey(keyId);
            RSAPublicKey existingKey = publicKeyCache.putIfAbsent(keyId, resolvedKey);
            return existingKey != null ? existingKey : resolvedKey;
        } catch (GeneralSecurityException | IllegalArgumentException ex) {
            logger.error("Erro ao construir chave pública do Cognito para kid {}", keyId, ex);
            throw new JWTVerificationException("Erro ao construir chave pública do Cognito");
        }
    }

    private RSAPublicKey fetchPublicKey(String keyId) throws GeneralSecurityException {
        JsonNode jwks = retrieveJwks();

        if (jwks == null || jwks.get("keys") == null || !jwks.get("keys").isArray()) {
            throw new JWTVerificationException("Resposta de chaves públicas do Cognito inválida");
        }

        for (JsonNode key : jwks.get("keys")) {
            if (keyId.equals(key.path("kid").asText(null))) {
                String modulus = key.path("n").asText(null);
                String exponent = key.path("e").asText(null);

                if (modulus == null || exponent == null) {
                    break;
                }

                byte[] modulusBytes = Base64.getUrlDecoder().decode(modulus);
                byte[] exponentBytes = Base64.getUrlDecoder().decode(exponent);

                KeyFactory keyFactory = KeyFactory.getInstance("RSA");
                RSAPublicKeySpec spec = new RSAPublicKeySpec(new BigInteger(1, modulusBytes),
                        new BigInteger(1, exponentBytes));
                return (RSAPublicKey) keyFactory.generatePublic(spec);
            }
        }

        throw new JWTVerificationException("Chave pública não encontrada para kid " + keyId);
    }

    private JsonNode retrieveJwks() {
        String jwksUrl = buildJwksUrl();
        try {
            return restTemplate.getForObject(jwksUrl, JsonNode.class);
        } catch (RestClientException ex) {
            logger.error("Erro ao buscar JWKS do Cognito na URL {}", jwksUrl, ex);
            throw new JWTVerificationException("Não foi possível buscar as chaves públicas do Cognito");
        }
    }

    private String buildJwksUrl() {
        return String.format("%s/%s/.well-known/jwks.json", cognitoUrl, userPoolId);
    }

    private String buildIssuer() {
        return String.format("%s/%s", cognitoUrl, userPoolId);
    }
}
