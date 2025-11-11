package cory.sakti.common.config;

import cory.sakti.common.dto.LoggingTransactionDTO;
import io.micrometer.tracing.Span;
import io.micrometer.tracing.TraceContext;
import io.micrometer.tracing.Tracer;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.time.Instant;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class RequestLoggingFilter extends OncePerRequestFilter {
    private final KafkaTemplate<String, LoggingTransactionDTO> kafkaTemplate;
    private final Tracer tracer;
    private static final String KAFKA_TOPIC = "transaction.logs";

    @Value("${spring.application.name}")
    private String serviceName;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        // Wrappers to cache request and response bodies so we can read them multiple times
        ContentCachingRequestWrapper requestWrapper = new ContentCachingRequestWrapper(request);
        ContentCachingResponseWrapper responseWrapper = new ContentCachingResponseWrapper(response);

        long startTime = System.currentTimeMillis();

        // Let the request go through the chain
        filterChain.doFilter(requestWrapper, responseWrapper);

        long duration = System.currentTimeMillis() - startTime;

        // After the request is handled, extract all the data
        String requestBody = new String(requestWrapper.getContentAsByteArray(), request.getCharacterEncoding());
        String responseBody = new String(responseWrapper.getContentAsByteArray(), response.getCharacterEncoding());

        // This is crucial to ensure the client receives the response
        responseWrapper.copyBodyToResponse();

        String traceId =  Optional.ofNullable(tracer.currentSpan())
                .map(Span::context)
                .map(TraceContext::traceId)
                .orElse(UUID.randomUUID().toString()); // Default value

        // Create the DTO
        LoggingTransactionDTO logData = new LoggingTransactionDTO(
                UUID.randomUUID().toString(),
                traceId,
                serviceName,
                request.getMethod(),
                request.getRequestURL().toString(),
                extractHeaders(request),
                requestBody,
                response.getStatus(),
                extractHeaders(response),
                responseBody,
                Instant.now(),
                duration
        );

        // Send to Kafka asynchronously
        kafkaTemplate.send(KAFKA_TOPIC, logData);
        logger.info("Kafka was sended!");
    }

    private Map<String, String> extractHeaders(HttpServletRequest request) {
        return Collections.list(request.getHeaderNames())
                .stream()
                // THE FIX IS HERE: Add the merge function (v1, v2) -> v1 + ", " + v2
                .collect(Collectors.toMap(Function.identity(), request::getHeader, (v1, v2) -> v1 + ", " + v2));
    }

    private Map<String, String> extractHeaders(HttpServletResponse response) {
        return response.getHeaderNames()
                .stream()
                // AND THE FIX IS HERE: Add the same merge function
                .collect(Collectors.toMap(Function.identity(), response::getHeader, (v1, v2) -> v1 + ", " + v2));
    }
}
