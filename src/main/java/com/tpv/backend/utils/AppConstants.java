package com.tpv.backend.utils;

/**
 * Centraliza las constantes de la aplicación para evitar "magic strings" y números sueltos.
 */
public final class AppConstants {

    // Constructor privado para evitar que alguien haga "new AppConstants()"
    private AppConstants() {
        throw new UnsupportedOperationException("Esta es una clase de utilidad y no puede instanciarse");
    }


    // CONSTANTES DE SEGURIDAD Y AUTH
    public static final class Security {
        public static final String AUTH_HEADER = "Authorization";
        public static final String TOKEN_PREFIX = "Bearer ";
        public static final String ROLE_PREFIX = "ROLE_";
        public static final String API_KEY_PREFIX = "sk_";

        // Claims del JWT
        public static final String CLAIM_USER_ID = "userId";
        public static final String CLAIM_ROLE = "role";


        public static final long JWT_EXPIRATION_MS = 86_400_000L; // 24 horas (1000 * 60 * 60 * 24)

        // Roles del sistema
        public static final String ROLE_ADMIN = "ADMIN";
        public static final String ROLE_SUPPORT = "SUPPORT";
        public static final String ROLE_MERCHANT = "MERCHANT";

        public static final String API_KEY_HEADER = "X-API-KEY";

        private Security() {}
    }

    // MENSAJES DE ERROR (EXCEPCIONES)
    public static final class ErrorMessages {
        // Auth
        public static final String CREDENTIALS_INVALID = "Credenciales inválidas";
        public static final String ACCOUNT_DISABLED = "Esta cuenta ha sido desactivada.";
        public static final String ACCOUNT_NOT_ACTIVE = "Tu cuenta está pendiente de activación o bloqueada. Revisa tu email.";
        public static final String PASS_INCORRECT = "La contraseña actual es incorrecta.";
        public static final String USER_NOT_FOUND = "Usuario no encontrado.";
        public static final String TOKEN_INVALID = "Token inválido";
        public static final String TOKEN_EXPIRED = "El token ha caducado";

        // Tickets
        public static final String TICKET_NOT_FOUND = "Ticket no encontrado";
        public static final String TICKET_ACCESS_DENIED = "No tienes permiso para ver o gestionar este ticket.";
        public static final String TICKET_DELEGATION_ERROR = "No puedes delegar un ticket que no es tuyo.";
        public static final String TICKET_CLOSED_NO_DELEGATE = "No se puede delegar un ticket cerrado.";
        public static final String TICKET_CLOSED_NO_MESSAGES = "No se pueden enviar mensajes a un ticket cerrado.";
        public static final String TICKET_CLOSED_NO_REOPEN = "No se puede cambiar el estado de un ticket cerrado.";

        // Valoraciones
        public static final String RATING_TICKET_NOT_CLOSED = "Solo se pueden valorar tickets cerrados (CLOSED).";
        public static final String RATING_NO_TECHNICIAN = "No se puede valorar un ticket sin técnico asignado.";
        public static final String RATING_ALREADY_EXISTS = "Este ticket ya ha sido valorado.";

        // Pagos
        public static final String MERCHANT_NOT_ACTIVE = "El comercio no está activo.";
        public static final String API_KEY_INVALID = "API Key inválida o comercio no encontrado";
        public static final String TRANSACTION_PROCESSED = "Esta transacción ya ha sido procesada o expirada.";
        public static final String REFUND_ACCESS_DENIED = "ACCESO DENEGADO: No puedes reembolsar una transacción que no es tuya.";

        // Generales
        public static final String MERCHANT_NOT_FOUND = "Comercio no encontrado.";
        public static final String EMAIL_ALREADY_EXISTS = "Ese email ya está registrado por otro usuario.";
        public static final String UNKNOWN_USER = "Usuario no reconocido";

        public static final String PLAN_NOT_FOUND = "Error crítico: El plan PREMIUM no existe.";
        public static final String PAYMENT_SESSION_INVALID = "Sesión de pago no válida o expirada";
        public static final String PAYMENT_SESSION_EXPIRED = "Esta sesión de pago ya ha expirado o ha sido completada.";
        public static final String TRANSACTION_NOT_FOUND = "Transacción no encontrada"; // (Genérico)
        public static final String TRANSACTION_OR_TOKEN_INVALID = "Transacción no encontrada o token inválido";
        public static final String API_KEY_ACCESS_DENIED = "ACCESO DENEGADO: API Key incorrecta para esta operación.";
        public static final String TECHNICIAN_NOT_FOUND = "El técnico destino no existe";
        public static final String STATUS_INVALID = "Estado inválido";
        public static final String REFUND_ONLY_COMPLETED = "Solo se pueden reembolsar transacciones completadas (COMPLETED).";
        public static final String REFUND_EXCEEDS_AMOUNT = "El importe excede el total cobrado disponible para devolución.";

        private ErrorMessages() {}
    }

    // MENSAJES DE ÉXITO O INFORMACIÓN (PARA EL FRONTEND)
    public static final class InfoMessages {
        public static final String REGISTER_SUCCESS = "Registro completado. Recibirás un email cuando el administrador valide tu cuenta.";
        public static final String PASS_UPDATED = "Contraseña actualizada correctamente.";
        public static final String PAYMENT_ACCEPTED = "Pago Aceptado";
        public static final String PAYMENT_ERROR_PREFIX = "Error: ";
        public static final String API_KEY_REGENERATED = "API Key regenerada exitosamente. Guarda esta clave, no se mostrará de nuevo.";

        private InfoMessages() {}
    }

    // LÓGICA DE NEGOCIO Y CONFIGURACIÓN
    public static final class Business {
        public static final String EMAIL_CONTENT_TYPE = "text/plain";
        public static final String DEFAULT_PAGE_SIZE_STR = "20"; // Para anotaciones que requieren String
        public static final int DEFAULT_PAGE_SIZE = 20;

        // Simulador de Pagos
        public static final int PAYMENT_FAILURE_CHANCE_PERCENT = 40; // 4 de 10
        public static final String PAYMENT_FAIL_REASON_BALANCE = "Saldo insuficiente";
        public static final String PAYMENT_FAIL_REASON_EXPIRED = "Tarjeta caducada";

        public static final String PATH_RESET_PASSWORD = "/reset-password?token=";
        public static final String PATH_CHECKOUT = "/checkout?token=";
        public static final String REFUND_REASON_API = "Reembolso vía API Externa";

        private Business() {}
    }

    // CONSTANTES DE RATE LIMITING
    public static final class RateLimit {
        public static final int USER_CAPACITY = 5;
        public static final int USER_REFILL_TOKENS = 5;
        public static final int USER_REFILL_DURATION_MINUTES = 1;

        public static final int MERCHANT_CAPACITY = 20;
        public static final int MERCHANT_REFILL_TOKENS = 20;
        public static final int MERCHANT_REFILL_DURATION_MINUTES = 1;

        public static final int EXPIRATION_DURATION_MINUTES = 10;

        public static final String ERROR_FIELD = "error";
        public static final String ERROR_MESSAGE = "Has excedido el límite de intentos. Inténtalo de nuevo más tarde.";
    }
}
