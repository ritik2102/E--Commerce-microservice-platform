package com.dailycodebuffer.CloudGateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.circuitbreaker.resilience4j.Resilience4JCircuitBreakerFactory;
import org.springframework.cloud.circuitbreaker.resilience4j.Resilience4JConfigBuilder;  // ✅ added
import org.springframework.cloud.client.circuitbreaker.Customizer;                        // ✅ correct package
import org.springframework.context.annotation.Bean;
import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import reactor.core.publisher.Mono;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;

@SpringBootApplication(scanBasePackages = "com")
public class CloudGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(CloudGatewayApplication.class, args);
    }
    
    @Bean
    KeyResolver userKeyResolver() {
        return exchange -> Mono.just("userKey"); // You can customize this to resolve keys based on request attributes
    }

    @Bean
    public Customizer<Resilience4JCircuitBreakerFactory> defaultCustomizer() {
        return factory -> factory.configureDefault(
            id -> new Resilience4JConfigBuilder(id)
                .circuitBreakerConfig(CircuitBreakerConfig.ofDefaults())
                .build());
    }
}