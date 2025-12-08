package com.tpv.backend.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.security.SecuritySchemes;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "API TPV Virtual - Grupo 19",
                version = "1.0.0",
                description = "Esta API ofrece servicios de pasarela de pagos segura para comercios electrónicos.\n\n" +
                        "**Equipo de Desarrollo (Grupo 19):**\n" +
                        "* Fabián Godoy Silvestre\n" +
                        "* Saúl Conejo Mínguez\n" +
                        "* Javier Sánchez Villaescusa\n" +
                        "* Wesley Fabián Murillo Castro\n\n" +
                        "**Servicios principales:**\n" +
                        "* **Gestión de Comercios:** Registro, autenticación y gestión de API Keys.\n" +
                        "* **Pasarela de Pagos:** Integración 'Server-to-Server' para procesar cobros.\n" +
                        "* **Sistema de Soporte:** Gestión de tickets e incidencias técnicas.\n" +
                        "* **Dashboard:** Consulta de transacciones y devoluciones.",
                contact = @Contact(
                        name = "Fabián Godoy Silvestre (Portavoz)",
                        email = "fgs36@gcloud.ua.es"
                ),
                license = @License(name = "Apache 2.0", url = "http://springdoc.org")
        ),
        servers = {
                @Server(url = "https://tpv-backend-cbbg.onrender.com", description = "Servidor de Producción (Render)"),
                @Server(url = "http://localhost:8080", description = "Servidor Local de Desarrollo")
        },
        security = {
                @SecurityRequirement(name = "bearerAuth"),
                @SecurityRequirement(name = "apiKeyAuth")
        }
)
@SecuritySchemes({
        @SecurityScheme(
                name = "bearerAuth",
                type = SecuritySchemeType.HTTP,
                scheme = "bearer",
                bearerFormat = "JWT",
                description = "Autenticación JWT para el Dashboard (Comercios y Técnicos)."
        ),
        @SecurityScheme(
                name = "apiKeyAuth",
                type = SecuritySchemeType.APIKEY,
                in = SecuritySchemeIn.HEADER,
                paramName = "X-API-KEY",
                description = "Autenticación Server-to-Server para la pasarela de pagos (Para integrar en otras tiendas)."
        )
})
public class OpenApiConfig {
}