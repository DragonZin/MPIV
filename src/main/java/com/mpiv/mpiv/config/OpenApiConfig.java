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
        version = "1.0.0",
        description = "Documentação interativa dos recursos públicos da plataforma MPIV.",
        contact = @Contact(name = "MPIV Team", email = "contato@mpiv.com"),
        license = @License(name = "Apache 2.0", url = "https://www.apache.org/licenses/LICENSE-2.0.html")
    )
)
public class OpenApiConfig {
}
