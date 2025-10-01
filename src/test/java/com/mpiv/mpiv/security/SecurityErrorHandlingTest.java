package com.mpiv.mpiv.security;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.mpiv.mpiv.controllers.FarmerController;
import com.mpiv.mpiv.services.FarmerService;

@WebMvcTest(controllers = FarmerController.class)
@Import({SecurityConfig.class,
        JwtAuthenticationFilter.class,
        RestAuthenticationEntryPoint.class,
        RestAccessDeniedHandler.class})
class SecurityErrorHandlingTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private FarmerService farmerService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UserDetailsService userDetailsService;

    @Test
    void whenRequestWithoutToken_thenReturnsUnauthorizedJson() throws Exception {
        mockMvc.perform(get("/api/farmer").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.message").value("Full authentication is required to access this resource"))
                .andExpect(jsonPath("$.path").value("/api/farmer"));
    }

    @Test
    void whenRequestWithInvalidToken_thenReturnsUnauthorizedJson() throws Exception {
        given(jwtService.decode(anyString())).willThrow(new JWTVerificationException("Invalid token"));

        mockMvc.perform(get("/api/farmer")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer invalid")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.error").value("invalid_token"))
                .andExpect(jsonPath("$.message").value("Invalid token"));
    }

    @Test
    void whenRequestWithTokenForMissingUser_thenReturnsUnauthorizedJson() throws Exception {
        DecodedJWT decodedJWT = mock(DecodedJWT.class);
        given(jwtService.decode(anyString())).willReturn(decodedJWT);
        given(decodedJWT.getSubject()).willReturn("missing-user");
        given(userDetailsService.loadUserByUsername("missing-user"))
                .willThrow(new UsernameNotFoundException("User missing"));

        mockMvc.perform(get("/api/farmer")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer valid")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.error").value("invalid_token"))
                .andExpect(jsonPath("$.message").value("User missing"));
    }
}
