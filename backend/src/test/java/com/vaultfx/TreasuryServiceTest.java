package com.vaultfx;

import com.vaultfx.domain.TradeRequest;
import com.vaultfx.domain.TradeStatus;
import com.vaultfx.domain.TradeType;
import com.vaultfx.service.TreasuryService;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class TreasuryServiceTest {

  @Test
  void dashboardIncludesSeededPositions() {
    TreasuryService service = new TreasuryService();

    assertThat(service.dashboard().positions()).hasSizeGreaterThanOrEqualTo(4);
    assertThat(service.dashboard().unreadNotifications()).isGreaterThan(0);
  }

  @Test
  void booksSmallTradeAndMarksExposure() {
    TreasuryService service = new TreasuryService();
    var trade = service.bookTrade(new TradeRequest(
        TradeType.SPOT,
        "EUR/USD",
        new BigDecimal("250000"),
        "CP-01",
        LocalDate.now().plusDays(2)));

    assertThat(trade.status()).isEqualTo(TradeStatus.BOOKED);
    assertThat(service.counterparties())
        .filteredOn(counterparty -> counterparty.id().equals("CP-01"))
        .first()
        .extracting(counterparty -> counterparty.currentExposureUsd())
        .isEqualTo(new BigDecimal("4550000.00"));
  }
}

