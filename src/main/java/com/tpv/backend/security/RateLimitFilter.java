package com.tpv.backend.security;

import com.tpv.backend.utils.AppConstants;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.BucketConfiguration;
import io.github.bucket4j.distributed.proxy.ProxyManager;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

@Component
public class RateLimitFilter implements Filter {

    private static final Logger logger = LoggerFactory.getLogger(RateLimitFilter.class);
    private final ProxyManager<byte[]> proxyManager;

    @Autowired
    public RateLimitFilter(ProxyManager<byte[]> proxyManager) {
        this.proxyManager = proxyManager;
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        String path = httpRequest.getRequestURI();

        String keyString = null;
        BucketConfiguration configuration = null;

        // Endpoints de Comercio
        if (path.startsWith("/api/payments/init") || path.startsWith("/api/refunds/external")) {
            String apiKey = httpRequest.getHeader(AppConstants.Security.API_KEY_HEADER);
            if (apiKey != null && !apiKey.isBlank()) {
                keyString = "rate_limit:merchant:" + apiKey;
                configuration = getMerchantConfig();
            } else {
                // Si no hay API Key, limitamos por IP con configuración de usuario para evitar abuso
                String ip = getClientIp(httpRequest);
                keyString = "rate_limit:ip:" + ip;
                configuration = getUserConfig();
            }
        }
        // Endpoints de Usuario Final
        else if (path.startsWith("/api/auth/") || path.startsWith("/api/payments/pay") || path.startsWith("/api/payments/check")) {
            String ip = getClientIp(httpRequest);
            keyString = "rate_limit:ip:" + ip;
            configuration = getUserConfig();
        }

        if (keyString != null) {
            try {
                byte[] keyBytes = keyString.getBytes(StandardCharsets.UTF_8);
                BucketConfiguration finalConfiguration = configuration;
                Bucket bucket = proxyManager.builder().build(keyBytes, () -> finalConfiguration);

                if (bucket.tryConsume(1)) {
                    chain.doFilter(request, response);
                } else {
                    HttpServletResponse httpResponse = (HttpServletResponse) response;
                    httpResponse.setStatus(429);
                    httpResponse.setContentType("application/json");
                    httpResponse.getWriter().write(AppConstants.RateLimit.ERROR_MESSAGE);
                }
            } catch (Exception e) {
                // Si se cae el rate limiter, permitimos la petición para no bloquear a las tiendas externas.
                logger.error("Error en RateLimitFilter: {}. Permitiendo petición (Fail Open).", e.getMessage());
                chain.doFilter(request, response);
            }
        } else {
            chain.doFilter(request, response);
        }
    }

    private String getClientIp(HttpServletRequest request) {
        String[] headers = {
                "X-Forwarded-For",
                "Proxy-Client-IP",
                "WL-Proxy-Client-IP",
                "HTTP_X_FORWARDED_FOR",
                "HTTP_X_FORWARDED",
                "HTTP_X_CLUSTER_CLIENT_IP",
                "HTTP_CLIENT_IP",
                "HTTP_FORWARDED_FOR",
                "HTTP_FORWARDED",
                "HTTP_VIA",
                "REMOTE_ADDR",
                "X-Real-IP"
        };

        for (String header : headers) {
            String ip = request.getHeader(header);
            if (ip != null && !ip.isEmpty() && !"unknown".equalsIgnoreCase(ip)) {
                // X-Forwarded-For puede contener múltiples IPs: "client, proxy1, proxy2"
                // Tomamos la primera que es la del cliente original
                if (ip.contains(",")) {
                    ip = ip.split(",")[0].trim();
                }
                return ip;
            }
        }
        return request.getRemoteAddr();
    }

    private BucketConfiguration getUserConfig() {
        return BucketConfiguration.builder()
                .addLimit(Bandwidth.builder()
                        .capacity(AppConstants.RateLimit.USER_CAPACITY)
                        .refillGreedy(AppConstants.RateLimit.USER_REFILL_TOKENS, Duration.ofMinutes(AppConstants.RateLimit.USER_REFILL_DURATION_MINUTES))
                        .build())
                .build();
    }

    private BucketConfiguration getMerchantConfig() {
        return BucketConfiguration.builder()
                .addLimit(Bandwidth.builder()
                        .capacity(AppConstants.RateLimit.MERCHANT_CAPACITY)
                        .refillGreedy(AppConstants.RateLimit.MERCHANT_REFILL_TOKENS, Duration.ofMinutes(AppConstants.RateLimit.MERCHANT_REFILL_DURATION_MINUTES))
                        .build())
                .build();
    }
}