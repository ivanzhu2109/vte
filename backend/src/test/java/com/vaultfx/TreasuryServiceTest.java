package com.vaultfx;

import com.vaultfx.domain.RateImportRequest;
import com.vaultfx.domain.RateQuote;
import com.vaultfx.domain.TradeRequest;
import com.vaultfx.domain.TradeStatus;
import com.vaultfx.domain.TradeType;
import com.vaultfx.service.TreasuryService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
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
    var trade =
        service.bookTrade(
            new TradeRequest(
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

  @Test
  void importsRatesAndAddsNotification() {
    TreasuryService service = new TreasuryService();

    var summary =
        service.importRates(
            new RateImportRequest(
                List.of(
                    new RateQuote(
                        "EUR/USD",
                        "1M",
                        new BigDecimal("1.08"),
                        new BigDecimal("1.09"),
                        new BigDecimal("1.085"),
                        LocalDate.now()))));

    assertThat(summary.imported()).isEqualTo(1);
    assertThat(service.notifications().get(0).type().name()).isEqualTo("RATE_IMPORT");
  }
}
