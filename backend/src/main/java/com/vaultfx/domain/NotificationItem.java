package com.vaultfx.domain;

import java.time.Instant;

public record NotificationItem(
    String id,
    NotificationType type,
    String message,
    boolean unread,
    Instant createdAt) {

  public NotificationItem withUnread(boolean unread) {
    return new NotificationItem(id, type, message, unread, createdAt);
  }
}

