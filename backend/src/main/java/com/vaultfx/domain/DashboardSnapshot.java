package com.vaultfx.domain;

import java.math.BigDecimal;
import java.util.List;

public record DashboardSnapshot(
    BigDecimal totalUsdPosition,
    BigDecimal totalExposureUsd,
    long unreadNotifications,
    List<CashPosition> positions,
    List<Trade> trades,
    List<NotificationItem> notifications) {
}

