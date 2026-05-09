package com.vaultfx.domain;

import java.math.BigDecimal;
import java.util.List;

public record DashboardSnapshot(
    BigDecimal totalUsdPosition,
    BigDecimal totalExposureUsd,
    int unreadNotifications,
    List<PositionRecord> positions,
    List<TradeRecord> trades,
    List<NotificationItem> notifications) {}
