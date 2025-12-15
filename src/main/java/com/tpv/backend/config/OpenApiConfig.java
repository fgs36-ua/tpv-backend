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
                description = """
                        Esta API ofrece servicios de pasarela de pagos segura para comercios electrónicos.
                        
                        **Equipo de Desarrollo (Grupo 19):**
                        * Fabián Godoy Silvestre
                        * Saúl Conejo Mínguez
                        * Javier Sánchez Villaescusa
                        * Wesley Fabián Murillo Castro
                        
                        **Servicios principales:**
                        * **Gestión de Comercios:** Registro, autenticación y gestión de API Keys.
                        * **Pasarela de Pagos:** Integración 'Server-to-Server' para procesar cobros.
                        * **Sistema de Soporte:** Gestión de tickets e incidencias técnicas.
                        * **Dashboard:** Consulta de transacciones y devoluciones.
                        
                        **Instrucciones de Acceso:**
                        1. **Token JWT (Panel de Control):** Regístrate como comercio (`/api/auth/register`) y espera la validación del administrador. Una vez activo, usa `/api/auth/login` para obtener el Token.
                        2. **X-API-KEY (Integración Pasarela):** Accede a tu perfil de comercio o usa el endpoint de regeneración de claves para obtener su `Secret Key`. Esta clave debe enviarse en la cabecera `X-API-KEY` para iniciar pagos.
                        
                        ---\s
                        
                        **Guía de Implementación para Tiendas Externas**
                        
                        1. **Iniciar Pago (Backend):** Tu servidor llama a `POST /api/v1/payments/init` enviando el importe y la URL de retorno (`callbackUrl`).
                        2. **Redirección:** Recibirás un `paymentUrl` y un `token`. Redirige el navegador de tu cliente a esa URL.
                        3. **Procesamiento:** El cliente introduce su tarjeta en nuestra pasarela segura.
                        4. **Retorno:** Al terminar, redirigimos al cliente a tu `callbackUrl` añadiendo los parámetros `?token=...` y `?status=...`.
                        5. **Verificación (Backend):** **¡IMPORTANTE!** Tu servidor debe capturar el token de la URL y llamar a `GET /api/v1/payments/verify/{token}` (con tu API Key) para confirmar que el pago es válido antes de entregar el pedido.
                        
                        ### 1. Ejemplo: Iniciar Pago y Redirigir
                        ```java
                        // Usa Java 11+ HttpClient
                        HttpClient client = HttpClient.newHttpClient();
                        String jsonBody = "{" +
                                "  \\"amount\\": 49.99," +
                                "  \\"callbackUrl\\": \\"[https://tu-tienda.com/api/callback/tpv](https://tu-tienda.com/api/callback/tpv)\\"," +
                                "  \\"externalReference\\": \\"ORDER-5001\\"" +
                                "}";
                        
                        HttpRequest request = HttpRequest.newBuilder()
                            .uri(URI.create("[https://tpv-backend-cbbg.onrender.com/api/v1/payments/init](https://tpv-backend-cbbg.onrender.com/api/v1/payments/init)"))
                            .header("Content-Type", "application/json")
                            .header("X-API-KEY", "sk_TU_CLAVE_SECRETA") // Tu clave secreta
                            .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                            .build();
                        
                        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
                        // Parsear response.body() para obtener 'paymentUrl' y redirigir al usuario
                        ```
                        
                        ### 2. Ejemplo: Recibir Retorno y Verificar
                        El usuario volverá a tu `callbackUrl` con parámetros (`?token=...&status=...`). Captura el token y verifícalo (no confies en el parametro status directamente):
                        ```java
                        String token = request.getParameter("token"); // Obtener de la URL
                        
                        HttpRequest verifyReq = HttpRequest.newBuilder()
                            .uri(URI.create("[https://tpv-backend-cbbg.onrender.com/api/v1/payments/verify/](https://tpv-backend-cbbg.onrender.com/api/v1/payments/verify/)" + token))
                            .header("X-API-KEY", "sk_TU_CLAVE_SECRETA")
                            .GET()
                            .build();
                        
                        HttpResponse<String> verifyRes = client.send(verifyReq, HttpResponse.BodyHandlers.ofString());
                        
                        if (verifyRes.statusCode() == 200 && verifyRes.body().contains("COMPLETED")) {
                            // PAGO CONFIRMADO: Entregar pedido
                            // RECOMENDACIÓN: Guardar 'token' en BD junto al pedido para futuros reembolsos.
                        } else {
                            // Error o intento de fraude
                        }
                        ```
                        
                        ### 3. Ejemplo: Reembolso Automático (Opcional)
                        Si un cliente cancela un pedido en tu tienda, puedes devolverle el dinero automáticamente llamando a nuestra API.
                        **REQUISITO:** Debes haber guardado en tu base de datos el `token` de la transacción original (obtenido en el paso 1 o 2).
                        ```java
                        String jsonRefund = "{" +
                                "  \\"transactionToken\\": \\"d78a... (Token guardado en tu BD)\\"," +
                                "  \\"amount\\": 15.50" +
                                "}";
                        
                        HttpRequest refundReq = HttpRequest.newBuilder()
                            .uri(URI.create("[https://tpv-backend-cbbg.onrender.com/api/v1/refunds/external](https://tpv-backend-cbbg.onrender.com/api/v1/refunds/external)"))
                            .header("Content-Type", "application/json")
                            .header("X-API-KEY", "sk_TU_CLAVE_SECRETA")
                            .POST(HttpRequest.BodyPublishers.ofString(jsonRefund))
                            .build();
                        
                        HttpResponse<String> refundRes = client.send(refundReq, HttpResponse.BodyHandlers.ofString());
                        ```
                        
                        **Nota:**
                        Esta API está abierta y puede usarse con el botón `Try it out` para facilitar las pruebas y la corrección. \
                        En la versión final de producción, se restringirá el acceso mediante políticas **CORS** para permitir peticiones únicamente desde el Frontend oficial, \
                        quedando esta página solo como documentación.""",

                contact = @Contact(
                        name = "Fabián Godoy Silvestre (Portavoz)",
                        email = "fgs36@gcloud.ua.es"
                ),
                license = @License(name = "Apache 2.0", url = "https://springdoc.org")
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