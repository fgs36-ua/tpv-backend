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

                        "--- \n\n" +
                        "**Guía de Implementación para Tiendas Externas**\n\n" +

                        "1. **Iniciar Pago (Backend):** Tu servidor llama a `POST /api/v1/payments/init` enviando el importe y la URL de retorno (`callbackUrl`).\n" +
                        "2. **Redirección:** Recibirás un `paymentUrl` y un `token`. Redirige el navegador de tu cliente a esa URL.\n" +
                        "3. **Procesamiento:** El cliente introduce su tarjeta en nuestra pasarela segura.\n" +
                        "4. **Retorno:** Al terminar, redirigimos al cliente a tu `callbackUrl` añadiendo los parámetros `?token=...` y `?ref=...`.\n" +
                        "5. **Verificación (Backend):** **¡IMPORTANTE!** Tu servidor debe capturar el token de la URL y llamar a `GET /api/v1/payments/verify/{token}` (con tu API Key) para confirmar que el pago es válido antes de entregar el pedido.\n\n" +

                        "### 1. Iniciar Pago y Redirigir (Backend)\n" +
                        "```java\n" +
                        "// Ejemplo en Java 11+ con HttpClient\n" +
                        "HttpClient client = HttpClient.newHttpClient();\n" +
                        "String jsonBody = \"{\" +\n" +
                        "        \"  \\\"amount\\\": 49.99,\" +\n" +
                        "        \"  \\\"callbackUrl\\\": \\\"[https://tu-tienda.com/api/callback/tpv](https://tu-tienda.com/api/callback/tpv)\\\",\" +\n" +
                        "        \"  \\\"externalReference\\\": \\\"ORDER-5001\\\"\" +\n" +
                        "        \"}\";\n" +
                        "\n" +
                        "HttpRequest request = HttpRequest.newBuilder()\n" +
                        "    .uri(URI.create(\"[https://tpv-backend-cbbg.onrender.com/api/v1/payments/init](https://tpv-backend-cbbg.onrender.com/api/v1/payments/init)\"))\n" +
                        "    .header(\"Content-Type\", \"application/json\")\n" +
                        "    .header(\"X-API-KEY\", \"sk_TU_CLAVE_SECRETA\") // Tu clave secreta\n" +
                        "    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))\n" +
                        "    .build();\n" +
                        "\n" +
                        "HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());\n" +
                        "// Parsear response.body() para obtener 'paymentUrl' y redirigir al usuario\n" +
                        "```\n\n" +

                        "### 2. Recibir Retorno y Verificar (Backend)\n" +
                        "El usuario volverá a tu `callbackUrl` con parámetros (`?token=...&ref=...`). Captura el token y verifícalo:\n" +
                        "```java\n" +
                        "String token = request.getParameter(\"token\"); // Obtener de la URL\n" +
                        "\n" +
                        "HttpRequest verifyReq = HttpRequest.newBuilder()\n" +
                        "    .uri(URI.create(\"[https://tpv-backend-cbbg.onrender.com/api/v1/payments/verify/](https://tpv-backend-cbbg.onrender.com/api/v1/payments/verify/)\" + token))\n" +
                        "    .header(\"X-API-KEY\", \"sk_TU_CLAVE_SECRETA\")\n" +
                        "    .GET()\n" +
                        "    .build();\n" +
                        "\n" +
                        "HttpResponse<String> verifyRes = client.send(verifyReq, HttpResponse.BodyHandlers.ofString());\n" +
                        "\n" +
                        "if (verifyRes.statusCode() == 200 && verifyRes.body().contains(\"COMPLETED\")) {\n" +
                        "    // PAGO CONFIRMADO: Entregar pedido\n" +
                        "} else {\n" +
                        "    // Error o intento de fraude\n" +
                        "}\n" +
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