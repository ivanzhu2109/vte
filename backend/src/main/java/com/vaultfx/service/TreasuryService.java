package com.vaultfx.service;

import com.vaultfx.domain.AuditEvent;
import com.vaultfx.domain.CashPosition;
import com.vaultfx.domain.Counterparty;
import com.vaultfx.domain.DashboardSnapshot;
import com.vaultfx.domain.NotificationItem;
import com.vaultfx.domain.NotificationType;
import com.vaultfx.domain.RateImportRequest;
import com.vaultfx.domain.RateQuote;
import com.vaultfx.domain.Trade;
import com.vaultfx.domain.TradeRequest;
import com.vaultfx.domain.TradeStatus;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Service;

@Service
public class TreasuryService {
  private static final BigDecimal HIGH_VALUE_THRESHOLD = new BigDecimal("5000000");

  private final List<CashPosition> positions = new ArrayList<>();
  private final List<Counterparty> counterparties = new ArrayList<>();
  private final List<Trade> trades = new ArrayList<>();
  private final List<NotificationItem> notifications = new ArrayList<>();
  private final List<RateQuote> rates = new ArrayList<>();
  private final List<AuditEvent> auditEvents = new ArrayList<>();

  private long tradeSequence = 1004;
  private long notificationSequence = 5004;
  private long auditSequence = 9004;

  public TreasuryService() {
    seedData();
  }

  public synchronized DashboardSnapshot dashboard() {
    return new DashboardSnapshot(
        positions.stream().map(CashPosition::usdEquivalent).reduce(BigDecimal.ZERO, BigDecimal::add),
        counterparties.stream().map(Counterparty::currentExposureUsd).reduce(BigDecimal.ZERO, BigDecimal::add),
        notifications.stream().filter(NotificationItem::unread).count(),
        List.copyOf(positions),
        List.copyOf(trades),
        List.copyOf(notifications));
  }

  public synchronized List<CashPosition> positions() {
    return List.copyOf(positions);
  }

  public synchronized List<Counterparty> counterparties() {
    return List.copyOf(counterparties);
  }

  public synchronized List<Trade> trades() {
    return List.copyOf(trades);
  }

  public synchronized List<NotificationItem> notifications() {
    return List.copyOf(notifications);
  }

  public synchronized List<RateQuote> rates() {
    return List.copyOf(rates);
  }

  public synchronized List<AuditEvent> auditEvents() {
    return List.copyOf(auditEvents);
  }

  public synchronized Trade bookTrade(TradeRequest request) {
    Objects.requireNonNull(request, "request");

    Counterparty counterparty = findCounterparty(request.counterpartyId());
    BigDecimal notional = request.notionalUsdEquivalent();
    TradeStatus status;
    String auditAction;
    String auditValue;

    if (counterparty.currentExposureUsd().add(notional).compareTo(counterparty.exposureLimitUsd()) > 0) {
      status = TradeStatus.BLOCKED;
      auditAction = "trade.blocked";
      auditValue = "limit breach for " + counterparty.id();
      pushNotification(NotificationType.LIMIT_BREACH, "Blocked " + request.currencyPair() + " for " + counterparty.name());
    } else if (notional.compareTo(HIGH_VALUE_THRESHOLD) > 0) {
      status = TradeStatus.PENDING_APPROVAL;
      auditAction = "trade.pending";
      auditValue = "requires treasurer approval";
      pushNotification(NotificationType.APPROVAL_REQUEST, "High value trade awaiting approval: " + request.currencyPair());
    } else {
      status = TradeStatus.BOOKED;
      updateExposure(counterparty.id(), counterparty.currentExposureUsd().add(notional));
      auditAction = "trade.booked";
      auditValue = "booked at " + notional;
      pushNotification(NotificationType.INFO, "Booked " + request.currencyPair() + " with " + counterparty.name());
    }

    Trade trade = new Trade(
        "TRD-" + tradeSequence++,
        request.type(),
        request.currencyPair(),
        notional,
        counterparty.id(),
        request.valueDate(),
        status,
        Instant.now());
    trades.add(0, trade);
    appendAudit("analyst", auditAction, trade.id(), null, auditValue);
    return trade;
  }

  public synchronized NotificationItem markNotificationRead(String id) {
    for (int i = 0; i < notifications.size(); i++) {
      NotificationItem notification = notifications.get(i);
      if (notification.id().equals(id)) {
        NotificationItem updated = notification.withUnread(false);
        notifications.set(i, updated);
        appendAudit("system", "notification.read", id, "true", "false");
        return updated;
      }
    }
    throw new IllegalArgumentException("Notification not found: " + id);
  }

  public synchronized List<RateQuote> importRates(RateImportRequest request) {
    Objects.requireNonNull(request, "request");
    List<RateQuote> imported = new ArrayList<>(request.quotes());
    imported.forEach(rates::add);
    while (rates.size() > 90) {
      rates.remove(0);
    }
    pushNotification(NotificationType.RATE_IMPORT, "Imported " + imported.size() + " FX rates");
    appendAudit("analyst", "rates.imported", "rate-sheet", null, String.valueOf(imported.size()));
    return List.copyOf(imported);
  }

  private Counterparty findCounterparty(String counterpartyId) {
    return counterparties.stream()
        .filter(counterparty -> counterparty.id().equals(counterpartyId))
        .findFirst()
        .orElseThrow(() -> new IllegalArgumentException("Counterparty not found: " + counterpartyId));
  }

  private void updateExposure(String counterpartyId, BigDecimal exposure) {
    for (int i = 0; i < counterparties.size(); i++) {
      Counterparty counterparty = counterparties.get(i);
      if (counterparty.id().equals(counterpartyId)) {
        counterparties.set(i, counterparty.withCurrentExposureUsd(exposure.setScale(2, RoundingMode.HALF_UP)));
        appendAudit("system", "counterparty.exposure.updated", counterpartyId, counterparty.currentExposureUsd().toPlainString(), exposure.toPlainString());
        return;
      }
    }
    throw new IllegalArgumentException("Counterparty not found: " + counterpartyId);
  }

  private void pushNotification(NotificationType type, String message) {
    notifications.add(0, new NotificationItem(
        "NTF-" + notificationSequence++,
        type,
        message,
        true,
        Instant.now()));
  }

  private void appendAudit(String actor, String action, String subject, String previousValue, String newValue) {
    auditEvents.add(0, new AuditEvent(
        "AUD-" + auditSequence++,
        actor,
        action,
        subject,
        previousValue,
        newValue,
        Instant.now()));
  }

  private void seedData() {
    positions.add(new CashPosition("Northwind Trading", "ACC-1001", "EUR", LocalDate.now().plusDays(1), new BigDecimal("3250000"), new BigDecimal("3510000")));
    positions.add(new CashPosition("Northwind Trading", "ACC-1002", "GBP", LocalDate.now().plusDays(1), new BigDecimal("1200000"), new BigDecimal("1524000")));
    positions.add(new CashPosition("Northwind Manufacturing", "ACC-2101", "JPY", LocalDate.now().plusDays(2), new BigDecimal("420000000"), new BigDecimal("2814000")));
    positions.add(new CashPosition("Northwind Manufacturing", "ACC-2102", "USD", LocalDate.now().plusDays(1), new BigDecimal("-2250000"), new BigDecimal("-2250000")));

    counterparties.add(new Counterparty("CP-01", "Citi", new BigDecimal("25000000"), new BigDecimal("4300000"), true));
    counterparties.add(new Counterparty("CP-02", "HSBC", new BigDecimal("18000000"), new BigDecimal("6200000"), true));
    counterparties.add(new Counterparty("CP-03", "JPMorgan", new BigDecimal("30000000"), new BigDecimal("12500000"), true));
    counterparties.add(new Counterparty("CP-04", "UBS", new BigDecimal("15000000"), new BigDecimal("3100000"), true));

    trades.add(new Trade("TRD-1003", com.vaultfx.domain.TradeType.FORWARD, "EUR/USD", new BigDecimal("6000000"), "CP-01", LocalDate.now().plusMonths(3), TradeStatus.PENDING_APPROVAL, Instant.now().minusSeconds(3600)));
    trades.add(new Trade("TRD-1002", com.vaultfx.domain.TradeType.SPOT, "GBP/USD", new BigDecimal("1000000"), "CP-02", LocalDate.now().plusDays(2), TradeStatus.BOOKED, Instant.now().minusSeconds(7200)));
    trades.add(new Trade("TRD-1001", com.vaultfx.domain.TradeType.SWAP, "USD/JPY", new BigDecimal("2500000"), "CP-03", LocalDate.now().plusMonths(1), TradeStatus.BOOKED, Instant.now().minusSeconds(10800)));

    notifications.add(new NotificationItem("NTF-5003", NotificationType.APPROVAL_REQUEST, "Treasury approval needed for TRD-1003", true, Instant.now().minusSeconds(1800)));
    notifications.add(new NotificationItem("NTF-5002", NotificationType.RATE_IMPORT, "Daily rates loaded successfully", false, Instant.now().minusSeconds(7200)));
    notifications.add(new NotificationItem("NTF-5001", NotificationType.LIMIT_BREACH, "HSBC exposure is above the configured limit band", true, Instant.now().minusSeconds(5400)));

    rates.add(new RateQuote("EUR/USD", "SPOT", new BigDecimal("1.0810"), new BigDecimal("1.0814"), new BigDecimal("1.0812"), LocalDate.now()));
    rates.add(new RateQuote("GBP/USD", "SPOT", new BigDecimal("1.2732"), new BigDecimal("1.2738"), new BigDecimal("1.2735"), LocalDate.now()));
    rates.add(new RateQuote("USD/JPY", "SPOT", new BigDecimal("149.80"), new BigDecimal("149.86"), new BigDecimal("149.83"), LocalDate.now()));
    rates.add(new RateQuote("EUR/USD", "3M", new BigDecimal("1.0860"), new BigDecimal("1.0866"), new BigDecimal("1.0863"), LocalDate.now()));

    auditEvents.add(new AuditEvent("AUD-9003", "admin", "counterparty.created", "CP-04", null, "UBS", Instant.now().minusSeconds(4000)));
    auditEvents.add(new AuditEvent("AUD-9002", "analyst", "rates.imported", "rate-sheet", null, "4", Instant.now().minusSeconds(3800)));
    auditEvents.add(new AuditEvent("AUD-9001", "trader", "trade.booked", "TRD-1002", null, "booked", Instant.now().minusSeconds(3500)));
  }
}
