package com.tpv.backend.config;

import com.sendgrid.SendGrid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SendGridConfig {

    // Leemos la clave del archivo properties (que a su vez lee de Render)
    @Value("${spring.sendgrid.api-key}")
    private String sendGridApiKey;

    // Creamos el "Bean" manualmente
    @Bean
    public SendGrid sendGrid() {
        return new SendGrid(sendGridApiKey);
    }
}