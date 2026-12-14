package com.pulsehook.engine.domain.entity;

import com.pulsehook.engine.domain.enums.NotificationChannel;
import com.pulsehook.engine.domain.enums.NotificationStatus;
import jakarta.persistence.*;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Entity
@Table (name = "notifications")
public class Notification {

    @Id
    private UUID id;

    @Column(name = "idempotency_key", nullable = false, unique = true, length = 255)
    private String idempotencyKey;

    @Enumerated(EnumType.STRING)
    @Column(name = "channel", nullable = false, length = 30)
    private NotificationChannel channel;

    @Column(name = "source_service", nullable = false, length = 100)
    private String sourceService;

    @Column(name = "recipient", nullable = false, length = 500)
    private String recipient;

    @Column(name = "payload", nullable = false, columnDefinition = "TEXT")
    private String payload;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private NotificationStatus status;

    @Column(name = "attempts", nullable = false)
    private Integer attempts;

    @Column(name = "max_attempts", nullable = false)
    private Integer maxAttempts;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    protected Notification () {

    }

    public  Notification(String idempotencyKey, NotificationChannel channel, String sourceService, String recipient, String payload){
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        this.id = UUID.randomUUID();
        this.idempotencyKey = idempotencyKey;
        this.channel = channel;
        this.sourceService = sourceService;
        this.recipient = recipient;
        this.payload = payload;
        this.status = NotificationStatus.RECEBIDA;
        this.attempts = 0;
        this.maxAttempts = 3;
        this.createdAt = now;
        this.updatedAt = now;
    }

    public void markAsProcessing(){
        this.status = this.status.transitionTo(NotificationStatus.EM_PROCESSAMENTO);
        this.updatedAt = OffsetDateTime.now(ZoneOffset.UTC);
    }

    public void markAsDelivered(){
        this.status = this.status.transitionTo(NotificationStatus.ENTREGUE);
        this.attempts += 1;
        this.updatedAt = OffsetDateTime.now(ZoneOffset.UTC);
    }
    public void scheduleRetry() {
        this.status = this.status.transitionTo(NotificationStatus.EM_RETENTATIVA);
        this.attempts += 1;
        this.updatedAt = OffsetDateTime.now(ZoneOffset.UTC);
    }

    public void markAsPermanentFailure() {
        this.status = this.status.transitionTo(NotificationStatus.FALHA_PERMANENTE);
        this.attempts += 1;
        this.updatedAt = OffsetDateTime.now(ZoneOffset.UTC);
    }

    public void replay(String updatedRecipient, String updatedPayload) {
        this.status = this.status.replay();
        if (updatedRecipient != null && !updatedRecipient.isBlank()) {
            this.recipient = updatedRecipient;
        }
        if (updatedPayload != null && !updatedPayload.isBlank()) {
            this.payload = updatedPayload;
        }
        this.updatedAt = OffsetDateTime.now(ZoneOffset.UTC);
    }

    public boolean hasReachedMaxAttempts() {
        return this.attempts >= this.maxAttempts;
    }

    public UUID getId() { return id; }
    public String getIdempotencyKey() { return idempotencyKey; }
    public NotificationChannel getChannel() { return channel; }
    public String getSourceService() { return sourceService; }
    public String getRecipient() { return recipient; }
    public String getPayload() { return payload; }
    public NotificationStatus getStatus() { return status; }
    public Integer getAttempts() { return attempts; }
    public Integer getMaxAttempts() { return maxAttempts; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; }


}
