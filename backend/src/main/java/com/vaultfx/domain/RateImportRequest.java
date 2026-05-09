package com.vaultfx.domain;

import java.util.List;
import jakarta.validation.constraints.NotEmpty;

public record RateImportRequest(@NotEmpty List<RateQuote> quotes) {
}

