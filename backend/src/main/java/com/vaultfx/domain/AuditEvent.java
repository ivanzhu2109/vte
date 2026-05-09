package com.vaultfx.domain;

import java.time.Instant;

public record AuditEvent(
    String id,
    String actor,
    String action,
    String subject,
    String previousValue,
    String newValue,
    Instant occurredAt) {
}

