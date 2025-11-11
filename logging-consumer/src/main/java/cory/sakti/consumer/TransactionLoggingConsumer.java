package cory.sakti.consumer;

import cory.sakti.common.dto.LoggingTransactionDTO;
import cory.sakti.common.entity.LoggingTransaction;
import cory.sakti.common.repository.LoggingTransactionRepository;
import cory.sakti.common.util.JsonUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class TransactionLoggingConsumer {
    private static final Logger log = LoggerFactory.getLogger(TransactionLoggingConsumer.class);
    private final LoggingTransactionRepository repository;

    public TransactionLoggingConsumer(LoggingTransactionRepository repository) {
        this.repository = repository;
    }

    @KafkaListener(topics = "transaction.logs", groupId = "logging-group")
    public void consumeLog(LoggingTransactionDTO logDto) {
        log.info("Received log with ID: {}", logDto.id());

        try {
            LoggingTransaction logEntity = new LoggingTransaction();

            // Map fields from DTO to Entity
            logEntity.setId(logDto.id());
            logEntity.setTraceId(logDto.traceId());
            logEntity.setServiceName(logDto.serviceName());
            logEntity.setRequestMethod(logDto.requestMethod());
            logEntity.setRequestUrl(logDto.requestUrl());
            logEntity.setResponseStatus(logDto.responseStatus());
            logEntity.setTimestamp(logDto.timestamp());
            logEntity.setDurationMs(logDto.durationMs());

            // Use JsonUtils from the common-library to convert maps/objects to JSON strings
            logEntity.setRequestHeaders(JsonUtils.toJson(logDto.requestHeaders()));
            logEntity.setRequestBody(logDto.requestBody()); // Already a string
            logEntity.setResponseHeaders(JsonUtils.toJson(logDto.responseHeaders()));
            logEntity.setResponseBody(logDto.responseBody()); // Already a string

            repository.save(logEntity);
            log.info("Successfully saved log ID: {}", logDto.id());

        } catch (Exception e) {
            log.error("Failed to process and save log DTO with ID: {}", logDto.id(), e);
            // Optionally, send to a dead-letter queue (DLQ) for later inspection
        }
    }
}
