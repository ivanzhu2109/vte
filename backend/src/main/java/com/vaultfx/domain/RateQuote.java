package com.vaultfx.domain;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDate;

public record RateQuote(
    @NotBlank String currencyPair,
    @NotBlank String tenor,
    @NotNull @Positive BigDecimal bid,
    @NotNull @Positive BigDecimal ask,
    @NotNull @Positive BigDecimal mid,
    @NotNull LocalDate effectiveDate) {}
