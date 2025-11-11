package cory.sakti.common.dto;

import java.time.Instant;
import java.util.Map;

public record LoggingTransactionDTO(
        String id,
        String traceId,
        String serviceName,
        String requestMethod,
        String requestUrl,
        Map<String, String> requestHeaders,
        String requestBody,
        int responseStatus,
        Map<String, String> responseHeaders,
        String responseBody,
        Instant timestamp,
        long durationMs
) implements Request {
}
