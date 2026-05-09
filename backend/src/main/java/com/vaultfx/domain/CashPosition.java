package com.vaultfx.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CashPosition(
    String legalEntity,
    String bankAccount,
    String currency,
    LocalDate valueDate,
    BigDecimal amount,
    BigDecimal usdEquivalent) {
}

