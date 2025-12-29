package com.tpv.backend.email;

import com.tpv.backend.entity.Merchant;
import org.springframework.stereotype.Component;

@Component
public class EmailComposer {

    // 1. Notificación al Admin de nuevo registro
    public EmailMessage buildNewMerchantNotice(String adminName, Merchant merchant) {
        String subject = "Nuevo Registro: " + merchant.getFiscalName();
        String body = """
                Hola %s,
                
                Se ha registrado un nuevo comercio en la plataforma:
                ----------------------------------------------------
                Empresa: %s
                Email: %s
                Teléfono: %s
                ----------------------------------------------------
                
                Entra al panel de administración para validarlo o bloquearlo.
                """.formatted(adminName, merchant.getFiscalName(), merchant.getContactEmail(), merchant.getPhone());

        return new EmailMessage(subject, body);
    }

    // 2. Recuperación de contraseña
    public EmailMessage buildPasswordRecovery(String link) {
        String subject = "Recuperación de Contraseña - TPV";
        String body = """
                Hola,
                
                Has solicitado restablecer tu contraseña.
                Para continuar, haz clic en el siguiente enlace:
                
                %s
                
                Si no has sido tú, ignora este mensaje.
                """.formatted(link);

        return new EmailMessage(subject, body);
    }

    // 3. Cuenta Activada (Bienvenida)
    public EmailMessage buildAccountActivated(String fiscalName, String loginUrl) {
        String subject = "¡Bienvenido a TPV! Tu cuenta ha sido activada";
        String body = """
                Hola %s,
                
                El administrador ha validado tu documentación.
                Ya puedes iniciar sesión en la plataforma para obtener tus API Keys y empezar a cobrar.
                
                Accede aquí: %s
                """.formatted(fiscalName, loginUrl);

        return new EmailMessage(subject, body);
    }

    // 4. Cuenta Bloqueada
    public EmailMessage buildAccountBlocked() {
        String subject = "AVISO: Cuenta Suspendida";
        String body = """
                Hola,
                
                Tu cuenta de comercio ha sido bloqueada por incumplir los términos de servicio.
                Si crees que es un error, contacta con soporte.
                """;

        return new EmailMessage(subject, body);
    }
}