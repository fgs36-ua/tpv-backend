package com.tpv.backend.config;

import com.tpv.backend.utils.AppConstants;
import io.github.bucket4j.distributed.ExpirationAfterWriteStrategy;
import io.github.bucket4j.distributed.proxy.ProxyManager;
import io.github.bucket4j.redis.lettuce.cas.LettuceBasedProxyManager;
import io.lettuce.core.RedisClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;

import java.time.Duration;

@Configuration
public class RateLimitConfig {

    @Bean
    public RedisClient redisClient(LettuceConnectionFactory connectionFactory) {
        String host = connectionFactory.getHostName();
        int port = connectionFactory.getPort();
        String password = connectionFactory.getPassword();
        boolean isSsl = connectionFactory.isUseSsl(); // Detecta si SSL está activado

        // Selecciona el protocolo correcto: rediss:// para SSL, redis:// para normal
        String protocol = isSsl ? "rediss://" : "redis://";

        String uri;
        if (password != null && !password.isEmpty()) {
            // Construye la URI
            uri = protocol + ":" + password + "@" + host + ":" + port;
        } else {
            uri = protocol + host + ":" + port;
        }

        return RedisClient.create(uri);
    }

    @Bean
    public ProxyManager<byte[]> redisProxyManager(RedisClient redisClient) {
        return LettuceBasedProxyManager.builderFor(redisClient)
                .withExpirationStrategy(
                        ExpirationAfterWriteStrategy.basedOnTimeForRefillingBucketUpToMax(
                                Duration.ofMinutes(AppConstants.RateLimit.EXPIRATION_DURATION_MINUTES)
                        )
                )
                .build();
    }
}

/**

 Version anterior que podia fallar

 package com.tpv.backend.config;

 import com.tpv.backend.utils.AppConstants;
 import io.github.bucket4j.distributed.ExpirationAfterWriteStrategy;
 import io.github.bucket4j.distributed.proxy.ProxyManager;
 import io.github.bucket4j.redis.lettuce.cas.LettuceBasedProxyManager;
 import io.lettuce.core.RedisClient;
 import org.springframework.context.annotation.Bean;
 import org.springframework.context.annotation.Configuration;
 import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;

 import java.time.Duration;

 @Configuration
 public class RateLimitConfig {

 @Bean
 public ProxyManager<byte[]> redisProxyManager(LettuceConnectionFactory connectionFactory) {

 RedisClient redisClient = (RedisClient) connectionFactory.getNativeClient();

 return LettuceBasedProxyManager.builderFor(redisClient)
 .withExpirationStrategy(
 ExpirationAfterWriteStrategy.basedOnTimeForRefillingBucketUpToMax(Duration.ofMinutes(AppConstants.RateLimit.EXPIRATION_DURATION_MINUTES))
 )
 .build();
 }
 }
 */