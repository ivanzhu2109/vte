package com.vaultfx.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record TradeRecord(
    String id,
    TradeType type,
    String currencyPair,
    BigDecimal notionalUsdEquivalent,
    String counterpartyId,
    LocalDate valueDate,
    TradeStatus status,
    Instant createdAt) {}
