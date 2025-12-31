package com.tpv.backend.config;

import com.tpv.backend.utils.AppConstants;
import io.github.bucket4j.distributed.ExpirationAfterWriteStrategy;
import io.github.bucket4j.distributed.proxy.ProxyManager;
import io.github.bucket4j.redis.lettuce.cas.LettuceBasedProxyManager;
import io.lettuce.core.RedisClient;
import io.lettuce.core.RedisURI;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;

import java.time.Duration;

@Configuration
public class RateLimitConfig {

    @Bean
    public RedisClient redisClient(LettuceConnectionFactory connectionFactory) {
        RedisURI.Builder builder = RedisURI.builder()
                .withHost(connectionFactory.getHostName())
                .withPort(connectionFactory.getPort())
                .withSsl(connectionFactory.isUseSsl());

        String password = connectionFactory.getPassword();
        if (password != null && !password.isEmpty()) {
            builder.withPassword(password.toCharArray());
        }

        return RedisClient.create(builder.build());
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