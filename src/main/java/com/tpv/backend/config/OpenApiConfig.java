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
                        **Frontend:** [https://tpv-frontend.vercel.app](https://tpv-frontend.vercel.app)
                        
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
                        
                        ### 1. Registro y Activación
                        1.  Usa el endpoint `POST /api/auth/register` para crear tu cuenta de comercio.
                        2.  **Espera la validación:** Un administrador debe activar tu cuenta manualmente.
                        3.  Recibirás un email de confirmación cuando tu cuenta esté activa.
                        
                        ### 2. Login y Obtención de API Key
                        1.  Haz login en `POST /api/auth/login`. Recibirás un **Token JWT**.
                        2.  Usa el botón **Authorize**, introduce el token en `bearerAuth` y pulsa *Authorize*.
                        3.  Genera tu clave secreta en `PUT /api/v1/merchants/regenerate-keys`.
                        4.  **Guarda esta API Key (`sk_...`)**: La necesitarás en la cabecera `X-API-KEY` para todas las operaciones de pago.
                        
                        ---
                        
                        ### 3. Flujo de Pagos
                        El proceso de pago sigue el siguiente flujo:
                        
                        ![Diagrama de Secuencia](/diagrama.png)
                        
                        **A. Iniciar Pago (Tu Backend -> TPV API)**
                        * Llama a `POST /api/v1/payments/init` con el importe y tu `callbackUrl`.
                        * Respuesta: Recibirás un `token` de sesión y una `paymentUrl`.
                        
                        **B. Redirección al Frontend (Navegador del Usuario)**
                        * Redirige al cliente a la `paymentUrl` recibida.
                        * El cliente introduce su tarjeta en nuestra pasarela.
                        * Puedes usar `POST /api/v1/payments/pay` para hacer pagos si no quieres ir al paymentUrl.
                        
                        **C. Retorno y Verificación (Tu Backend)**
                        * Al finalizar, redirigimos al usuario a tu `callbackUrl` con los parámetros `?token=...&status=...`.
                        * Tu servidor debe capturar ese token y llamar a `GET /api/v1/payments/verify/{token}` usando tu API Key.
                        * Solo si el estado es `COMPLETED` debes dar el pedido por pagado.
                        
                        ### 4. Devoluciones
                        * Usa `POST /api/v1/refunds/external` con el `token` de la transacción original para realizar reembolsos totales o parciales.
                        """,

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