package com.vaultfx.domain;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDate;

public record TradeRequest(
    @NotNull TradeType type,
    @NotBlank String currencyPair,
    @NotNull @Positive BigDecimal notionalUsdEquivalent,
    @NotBlank String counterpartyId,
    @NotNull LocalDate valueDate) {}
