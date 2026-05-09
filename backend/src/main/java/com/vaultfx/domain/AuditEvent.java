package com.vaultfx.domain;

import java.time.Instant;

public record AuditEvent(
    String id,
    String action,
    String actor,
    String subject,
    Instant occurredAt,
    String previousValue,
    String newValue) {}
