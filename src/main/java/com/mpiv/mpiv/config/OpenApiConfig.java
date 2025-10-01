package com.mpiv.mpiv.config;

import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;

@Configuration
@OpenAPIDefinition(
    info = @Info(
        title = "MPIV API",
        description = "API para gestão de produtores, pastagens, imagens de satélite e índices de vegetação do projeto MPIV.",
        version = "v1",
        contact = @Contact(
            name = "Equipe MPIV",
            email = "contato@mpiv.com",
            url = "https://example.com/mpiv"
        ),
        license = @License(
            name = "Apache 2.0",
            url = "https://www.apache.org/licenses/LICENSE-2.0.html"
        )
    )
)
public class OpenApiConfig {
}
