package com.vaultfx.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record TradeRequest(
    @NotNull TradeType type,
    @NotBlank String currencyPair,
    @NotNull @Positive BigDecimal notionalUsdEquivalent,
    @NotBlank String counterpartyId,
    @NotNull LocalDate valueDate) {
}

