package com.vaultfx.domain;

import java.time.Instant;

public record NotificationItem(
    String id,
    NotificationType type,
    String message,
    Instant createdAt,
    boolean unread) {}
