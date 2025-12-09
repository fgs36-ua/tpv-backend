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
                        "* **Dashboard:** Consulta de transacciones y devoluciones.\n\n" +

                        "**Instrucciones de Acceso:**\n" +
                        "1. **Token JWT (Panel de Control):** Regístrate como comercio (`/api/auth/register`) y espera la validación del administrador. Una vez activo, usa `/api/auth/login` para obtener el Token.\n" +
                        "2. **X-API-KEY (Integración Pasarela):** Accede a tu perfil de comercio o use el endpoint de regeneración de claves para obtener su `Secret Key`. Esta clave debe enviarse en la cabecera `X-API-KEY` para iniciar pagos.\n\n" +

                        "**Guía de Integración:**\n" +
                        "**ADVERTENCIA DE SEGURIDAD:** El siguiente código debe ejecutarse siempre desde vuestro Servidor (Backend). **Nunca expongais vuestra Clave Secreta (`sk_`) en el código del Frontend (Navegador).**\n\n" +

                        "A continuación se muestra un ejemplo de cómo integrar la pasarela en tu tienda utilizando JavaScript (Node.js):\n" +
                        "```javascript\n" +
                        "// Ejemplo de integración con la API (Server-side)\n" +
                        "const response = await fetch('[https://tpv-backend-cbbg.onrender.com/api/v1/payments/init](https://tpv-backend-cbbg.onrender.com/api/v1/payments/init)', {\n" +
                        "  method: 'POST',\n" +
                        "  headers: {\n" +
                        "    'Content-Type': 'application/json',\n" +
                        "    'X-API-KEY': 'sk_TU_CLAVE_SECRETA'  // Reemplaza con tu clave secreta\n" +
                        "  },\n" +
                        "  body: JSON.stringify({\n" +
                        "    amount: 49.99,\n" +
                        "    callbackUrl: '[https://tu-tienda.com/checkout/success](https://tu-tienda.com/checkout/success)',\n" +
                        "    externalReference: 'ORDER-123'\n" +
                        "  })\n" +
                        "});\n" +
                        "\n" +
                        "const { paymentUrl } = await response.json();\n" +
                        "// Redirige al usuario a paymentUrl para completar el pago\n" +
                        "```\n\n" +

                        "**Nota:**\n" +
                        "Esta API está abierta y puede usarse con el botón `Try it out` para facilitar las pruebas y la corrección. " +
                        "En la versión final de producción, se restringirá el acceso mediante políticas **CORS** para permitir peticiones únicamente desde el Frontend oficial, " +
                        "quedando esta página solo como documentación.",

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