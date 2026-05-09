package com.vaultfx.domain;

import java.math.BigDecimal;

public record Counterparty(
    String id,
    String name,
    BigDecimal exposureLimitUsd,
    BigDecimal currentExposureUsd,
    boolean active) {

  public Counterparty withCurrentExposureUsd(BigDecimal currentExposureUsd) {
    return new Counterparty(id, name, exposureLimitUsd, currentExposureUsd, active);
  }
}

