package com.vaultfx.domain;

import java.math.BigDecimal;

public record CounterpartyRecord(
    String id,
    String name,
    boolean active,
    BigDecimal exposureLimitUsd,
    BigDecimal currentExposureUsd) {}
