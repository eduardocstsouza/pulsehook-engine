CREATE TABLE notifications (
    id UUID PRIMARY KEY,
    idempotency_key VARCHAR(255) NOT NULL ,
    channel VARCHAR(30) NOT NULL,
    source_service VARCHAR(100) NOT NULL,
    recipient VARCHAR(500) NOT NULL,
    payload TEXT NOT NULL ,
    status VARCHAR(30) NOT NULL ,
    attempts INTEGER NOT NULL DEFAULT 0,
    max_attempts INTEGER NOT NULL DEFAULT 3,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,

    CONSTRAINT uk_notifications_idempotency_key UNIQUE (idempotency_key)
);

CREATE INDEX idx_notifications_status ON notifications (status);
CREATE INDEX idx_notifications_created_at ON notifications (created_at DESC);

CREATE TABLE delivery_attempts (
    id UUID PRIMARY KEY ,
    notification_id UUID NOT NULL,
    attempt_number INTEGER NOT NULL,
    http_status INTEGER,
    latency_ms BIGINT NOT NULL,
    response_body TEXT,
    error_reason VARCHAR(500),
    attempted_at TIMESTAMP WITH TIME ZONE NOT NULL ,

    CONSTRAINT fk_delivery_attempts_notification
        FOREIGN KEY (notification_id)
            REFERENCES notifications (id)
            ON DELETE CASCADE
);

CREATE INDEX idx_delivery_attempts_notification_id ON delivery_attempts (notification_id);