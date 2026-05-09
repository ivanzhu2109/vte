package com.vaultfx.web;

import com.vaultfx.domain.AuditEvent;
import com.vaultfx.domain.CounterpartyRecord;
import com.vaultfx.domain.DashboardSnapshot;
import com.vaultfx.domain.ImportSummary;
import com.vaultfx.domain.NotificationItem;
import com.vaultfx.domain.RateImportRequest;
import com.vaultfx.domain.RateQuote;
import com.vaultfx.domain.TradeRecord;
import com.vaultfx.domain.TradeRequest;
import com.vaultfx.service.TreasuryService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class TreasuryController {
  private final TreasuryService treasuryService;

  public TreasuryController(TreasuryService treasuryService) {
    this.treasuryService = treasuryService;
  }

  @GetMapping("/dashboard")
  public DashboardSnapshot dashboard() {
    return treasuryService.dashboard();
  }

  @GetMapping("/positions")
  public List<com.vaultfx.domain.PositionRecord> positions() {
    return treasuryService.positions();
  }

  @GetMapping("/trades")
  public List<TradeRecord> trades() {
    return treasuryService.trades();
  }

  @PostMapping("/trades")
  public TradeRecord bookTrade(@Valid @RequestBody TradeRequest request) {
    return treasuryService.bookTrade(request);
  }

  @GetMapping("/counterparties")
  public List<CounterpartyRecord> counterparties() {
    return treasuryService.counterparties();
  }

  @GetMapping("/notifications")
  public List<NotificationItem> notifications() {
    return treasuryService.notifications();
  }

  @PatchMapping("/notifications/{id}/read")
  public NotificationItem markNotificationRead(@PathVariable String id) {
    return treasuryService.markNotificationRead(id);
  }

  @GetMapping("/rates")
  public List<RateQuote> rates() {
    return treasuryService.rates();
  }

  @PostMapping("/rates/import")
  public ImportSummary importRates(@Valid @RequestBody RateImportRequest request) {
    return treasuryService.importRates(request);
  }

  @GetMapping("/audit")
  public List<AuditEvent> audit() {
    return treasuryService.audit();
  }
}
