package com.vaultfx.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record RateQuote(
    @NotBlank String currencyPair,
    @NotBlank String tenor,
    @NotNull @Positive BigDecimal bid,
    @NotNull @Positive BigDecimal ask,
    @NotNull @Positive BigDecimal mid,
    @NotNull LocalDate effectiveDate) {
}

