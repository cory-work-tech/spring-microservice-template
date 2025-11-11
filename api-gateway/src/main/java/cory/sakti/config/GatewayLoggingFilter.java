package cory.sakti.config;

import cory.sakti.common.dto.LoggingTransactionDTO;
import io.micrometer.tracing.Span;
import io.micrometer.tracing.TraceContext;
import io.micrometer.tracing.Tracer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatusCode;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class GatewayLoggingFilter implements GlobalFilter, Ordered {

    private final KafkaTemplate<String, LoggingTransactionDTO> kafkaTemplate;
    private final Tracer tracer;

    @Value("${spring.application.name}")
    private String serviceName;
    private static final String KAFKA_TOPIC = "transaction.logs";


    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        long startTime = System.currentTimeMillis();

        // Let the chain complete, and then execute the logging logic
        return chain.filter(exchange).then(Mono.fromRunnable(() -> {
            long duration = System.currentTimeMillis() - startTime;
            String traceId =  Optional.ofNullable(tracer.currentSpan())
                    .map(Span::context)
                    .map(TraceContext::traceId)
                    .orElse(UUID.randomUUID().toString());

            // Extract request data
            String requestMethod = exchange.getRequest().getMethod().name();
            String requestUrl = exchange.getRequest().getURI().toString(); // This is the FULL URL
            Map<String, String> requestHeaders = exchange.getRequest().getHeaders().toSingleValueMap();

            // Extract response data
            Integer responseStatus = getRawStatusCode(exchange.getResponse().getStatusCode());
            Map<String, String> responseHeaders = exchange.getResponse().getHeaders().toSingleValueMap();

            // Create the DTO. Note: Body logging is more complex in reactive filters
            // and is omitted here for clarity and stability. We're capturing the most important data.
            LoggingTransactionDTO logData = new LoggingTransactionDTO(
                    UUID.randomUUID().toString(),
                    traceId,
                    serviceName, // Will be "api-gateway"
                    requestMethod,
                    requestUrl,
                    requestHeaders,
                    "[Request Body Not Logged at Gateway]",
                    responseStatus,
                    responseHeaders,
                    "[Response Body Not Logged at Gateway]",
                    Instant.now(),
                    duration
            );

            // Send to Kafka
            kafkaTemplate.send(KAFKA_TOPIC, logData);
            log.info("Kafka was Send!");
        }));
    }

    @Override
    public int getOrder() {
        // Run this filter at the end of the chain to ensure response data is available
        return Ordered.LOWEST_PRECEDENCE;
    }

    private Integer getRawStatusCode(HttpStatusCode httpStatusCode) {
        return httpStatusCode != null ? httpStatusCode.value() : null;
    }

}
