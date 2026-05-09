package com.vaultfx.domain;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record RateImportRequest(@NotEmpty @Valid List<RateQuote> quotes) {}
