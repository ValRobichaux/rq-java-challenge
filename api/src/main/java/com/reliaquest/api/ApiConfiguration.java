package com.reliaquest.api;

import java.time.Duration;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.web.client.RestTemplate;

/**
 * Configuration class for the API module.
 * Enables caching, retry mechanisms, and configures the REST template.
 */
@Configuration
@EnableCaching
@EnableRetry
public class ApiConfiguration {

    /**
     * Creates a configured RestTemplate bean with connection and read timeouts.
     *
     * @param builder the RestTemplateBuilder to configure
     * @return configured RestTemplate instance
     */
    @Bean
    public RestTemplate restTemplate(RestTemplateBuilder builder) {
        return builder.setConnectTimeout(Duration.ofSeconds(3))
                .setReadTimeout(Duration.ofSeconds(3))
                .build();
    }
}
