package cory.sakti.common.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;

import java.time.Instant;

@Entity
@Setter
@Getter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = "logging_transaction")
public class LoggingTransaction {
    @Id
    private String id;

    private String traceId;
    private String serviceName;
    private String requestMethod;

    @Column(columnDefinition = "TEXT")
    private String requestUrl;

    @Column(columnDefinition = "TEXT")
    private String requestHeaders;

    @Column(columnDefinition = "TEXT")
    private String requestBody;

    private int responseStatus;

    @Column(columnDefinition = "TEXT")
    private String responseHeaders;

    @Column(columnDefinition = "TEXT")
    private String responseBody;

    private Instant timestamp;
    private long durationMs;

    // Getters and Setters...
}
