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
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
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
                        * **Pasarela de Pagos:** Integración 'Server-to-Server' para procesar cobros.
                        * **Devoluciones:** Reembolsos totales o parciales vía API.
                        
                        ### 1. Registro y Obtención de API Key
                        1.  Accede al frontend y regístrate como comercio.
                        2.  **Espera la validación:** Un administrador debe activar tu cuenta manualmente.
                        3.  Recibirás un email de confirmación cuando tu cuenta esté activa.
                        4.  Inicia sesión en el frontend y ve a **Configuración > Credenciales API** para generar tu API Key (`sk_...`).
                        5.  **Guarda esta API Key**: La necesitarás en la cabecera `X-API-KEY` para todas las operaciones de pago.
                        
                        ---
                        
                        ### 2. Flujo de Pagos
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
                        
                        ### 3. Devoluciones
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
                @SecurityRequirement(name = "apiKeyAuth")
        }
)
@SecuritySchemes({
        @SecurityScheme(
                name = "apiKeyAuth",
                type = SecuritySchemeType.APIKEY,
                in = SecuritySchemeIn.HEADER,
                paramName = "X-API-KEY",
                description = "Autenticación Server-to-Server para la pasarela de pagos (Para integrar en otras tiendas)."
        )
})
public class OpenApiConfig {

    @Bean
    public GroupedOpenApi serverToServerApi() {
        return GroupedOpenApi.builder()
                .group("server-to-server")
                .pathsToMatch("/api/v1/payments/**", "/api/v1/refunds/external")
                .build();
    }
}