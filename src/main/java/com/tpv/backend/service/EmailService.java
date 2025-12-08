package com.tpv.backend.service;

import com.sendgrid.Method;
import com.sendgrid.Request;
import com.sendgrid.Response;
import com.sendgrid.SendGrid;
import com.sendgrid.helpers.mail.Mail;
import com.sendgrid.helpers.mail.objects.Content;
import com.sendgrid.helpers.mail.objects.Email;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
public class EmailService {

    @Autowired
    private SendGrid sendGrid; // Spring lo inyecta solo al ver la api-key en properties

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Async
    public void sendEmail(String to, String subject, String body) {
        // 1. Construir el email
        Email from = new Email(fromEmail);
        Email toAddress = new Email(to);
        Content content = new Content("text/plain", body);
        Mail mail = new Mail(from, subject, toAddress, content);

        // 2. Preparar la petición a la API
        Request request = new Request();
        try {
            request.setMethod(Method.POST);
            request.setEndpoint("mail/send");
            request.setBody(mail.build());

            // 3. Enviar
            Response response = sendGrid.api(request);

            // Validar respuesta
            if (response.getStatusCode() >= 200 && response.getStatusCode() < 300) {
                System.out.println("Email enviado a: " + to + " (SendGrid: " + response.getStatusCode() + ")");
            } else {
                System.err.println("Error SendGrid: " + response.getBody());
            }

        } catch (IOException e) {
            System.err.println("Excepción enviando email: " + e.getMessage());
        }
    }
}