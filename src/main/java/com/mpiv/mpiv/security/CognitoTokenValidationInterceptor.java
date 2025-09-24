package com.mpiv.mpiv.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Interceptor responsável por validar o token JWT enviado nas requisições aos
 * endpoints protegidos da aplicação.
 */
@Component
public class CognitoTokenValidationInterceptor implements HandlerInterceptor {

    private static final Logger logger = LoggerFactory.getLogger(CognitoTokenValidationInterceptor.class);

    private final CognitoJwtService cognitoJwtService;

    public CognitoTokenValidationInterceptor(CognitoJwtService cognitoJwtService) {
        this.cognitoJwtService = cognitoJwtService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String authorizationHeader = request.getHeader("Authorization");

        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            String token = authorizationHeader.substring(7);

            try {
                DecodedJWT jwt = cognitoJwtService.validate(token);
                request.setAttribute("cognitoUser", jwt.getClaims());
                return true;
            } catch (JWTVerificationException e) {
                logger.error("Token JWT do Cognito inválido: {}", e.getMessage());
            } catch (Exception e) {
                logger.error("Erro ao validar token do Cognito", e);
            }
        } else {
            logger.debug("Requisição sem cabeçalho Authorization ou com formato inválido.");
        }

        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        return false;
    }
}
