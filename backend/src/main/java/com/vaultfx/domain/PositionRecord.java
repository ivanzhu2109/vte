package com.vaultfx.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PositionRecord(
    String legalEntity,
    String bankAccount,
    String currency,
    LocalDate valueDate,
    BigDecimal usdEquivalent) {}
