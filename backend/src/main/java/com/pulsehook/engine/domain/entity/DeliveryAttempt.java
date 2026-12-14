package com.pulsehook.engine.domain.entity;


import jakarta.persistence.*;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Entity
@Table (name = "delivery_attempts")
public class DeliveryAttempt {

    @Id
    private UUID id;

    @ManyToOne (fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "notification_id", nullable = false)
    private Notification notification;

    @Column(name = "attempt_number", nullable = false)
    private Integer attemptNumber;

    @Column(name = "http_status")
    private Integer httpStatus;

    @Column(name = "latency_ms", nullable = false)
    private Long latencyMs;

    @Column(name = "response_body", columnDefinition = "TEXT")
    private String responseBody;

    @Column(name = "error_reason", length = 500)
    private String errorReason;

    @Column(name = "attempted_at", nullable = false)
    private OffsetDateTime attemptedAt;

    protected DeliveryAttempt() {
    }

    public DeliveryAttempt(Notification notification, Integer attemptNumber, Integer httpStatus, Long latencyMs, String responseBody, String errorReason) {
        this.id = UUID.randomUUID();
        this.notification = notification;
        this.attemptNumber = attemptNumber;
        this.httpStatus = httpStatus;
        this.latencyMs = latencyMs;
        this.responseBody = responseBody;
        this.errorReason = errorReason;
        this.attemptedAt = OffsetDateTime.now(ZoneOffset.UTC);
    }

    public UUID getId() { return id; }
    public Notification getNotification() { return notification; }
    public Integer getAttemptNumber() { return attemptNumber; }
    public Integer getHttpStatus() { return httpStatus; }
    public Long getLatencyMs() { return latencyMs; }
    public String getResponseBody() { return responseBody; }
    public String getErrorReason() { return errorReason; }
    public OffsetDateTime getAttemptedAt() { return attemptedAt; }
}

