package com.vaultfx.service;

import com.vaultfx.domain.AuditEvent;
import com.vaultfx.domain.CounterpartyRecord;
import com.vaultfx.domain.DashboardSnapshot;
import com.vaultfx.domain.ImportSummary;
import com.vaultfx.domain.NotificationItem;
import com.vaultfx.domain.NotificationType;
import com.vaultfx.domain.PositionRecord;
import com.vaultfx.domain.RateImportRequest;
import com.vaultfx.domain.RateQuote;
import com.vaultfx.domain.TradeRecord;
import com.vaultfx.domain.TradeRequest;
import com.vaultfx.domain.TradeStatus;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class TreasuryService {
  private static final BigDecimal APPROVAL_THRESHOLD = new BigDecimal("5000000");
  private static final BigDecimal ZERO = new BigDecimal("0.00");

  private final Clock clock;
  private final List<PositionRecord> positions = new ArrayList<>();
  private final List<TradeRecord> trades = new ArrayList<>();
  private final List<CounterpartyState> counterparties = new ArrayList<>();
  private final List<NotificationItem> notifications = new ArrayList<>();
  private final List<AuditEvent> auditTrail = new ArrayList<>();
  private final List<RateQuote> rateBook = new ArrayList<>();
  private final Map<String, CounterpartyState> counterpartyIndex = new HashMap<>();

  public TreasuryService() {
    this(Clock.systemUTC());
  }

  TreasuryService(Clock clock) {
    this.clock = clock;
    seedData();
  }

  public DashboardSnapshot dashboard() {
    return new DashboardSnapshot(
        positions.stream().map(PositionRecord::usdEquivalent).reduce(ZERO, BigDecimal::add),
        counterparties.stream()
            .map(CounterpartyState::currentExposureUsd)
            .reduce(ZERO, BigDecimal::add),
        (int) notifications.stream().filter(NotificationItem::unread).count(),
        positions(),
        trades(),
        notifications());
  }

  public List<PositionRecord> positions() {
    return positions.stream()
        .sorted(Comparator.comparing(PositionRecord::usdEquivalent).reversed())
        .toList();
  }

  public List<TradeRecord> trades() {
    return trades.stream()
        .sorted(Comparator.comparing(TradeRecord::createdAt).reversed())
        .toList();
  }

  public List<CounterpartyRecord> counterparties() {
    return counterparties.stream()
        .map(
            state ->
                new CounterpartyRecord(
                    state.id(),
                    state.name(),
                    state.active(),
                    scale(state.exposureLimitUsd()),
                    scale(state.currentExposureUsd())))
        .sorted(Comparator.comparing(CounterpartyRecord::name))
        .toList();
  }

  public List<NotificationItem> notifications() {
    return notifications.stream()
        .sorted(Comparator.comparing(NotificationItem::createdAt).reversed())
        .toList();
  }

  public List<RateQuote> rates() {
    return rateBook.stream()
        .sorted(Comparator.comparing(RateQuote::effectiveDate).reversed().thenComparing(RateQuote::currencyPair))
        .toList();
  }

  public List<AuditEvent> audit() {
    return auditTrail.stream()
        .sorted(Comparator.comparing(AuditEvent::occurredAt).reversed())
        .toList();
  }

  public TradeRecord bookTrade(TradeRequest request) {
    CounterpartyState counterparty =
        counterpartyIndex.getOrDefault(request.counterpartyId(), null);
    if (counterparty == null) {
      throw new NoSuchElementException("Unknown counterparty " + request.counterpartyId());
    }
    if (!counterparty.active()) {
      throw new IllegalStateException("Counterparty " + request.counterpartyId() + " is inactive");
    }

    BigDecimal notional = scale(request.notionalUsdEquivalent());
    Instant now = Instant.now(clock);
    TradeStatus status;

    if (notional.compareTo(counterparty.exposureLimitUsd().subtract(counterparty.currentExposureUsd())) > 0) {
      status = TradeStatus.BLOCKED_LIMIT;
      notifications.add(
          new NotificationItem(
              nextId("NTF"),
              NotificationType.LIMIT_BREACH,
              "Trade for " + request.currencyPair() + " exceeds counterparty limit at " + counterparty.name(),
              now,
              true));
      recordAudit(
          "TRADE_BLOCKED",
          "treasury-system",
          request.counterpartyId(),
          null,
          notional.toPlainString());
    } else if (notional.compareTo(APPROVAL_THRESHOLD) > 0) {
      status = TradeStatus.PENDING_APPROVAL;
      notifications.add(
          new NotificationItem(
              nextId("NTF"),
              NotificationType.APPROVAL_REQUEST,
              "High-value trade awaiting treasurer approval for " + request.currencyPair(),
              now,
              true));
      recordAudit(
          "TRADE_PENDING_APPROVAL",
          "treasury-system",
          request.counterpartyId(),
          null,
          notional.toPlainString());
    } else {
      status = TradeStatus.BOOKED;
      BigDecimal before = counterparty.currentExposureUsd();
      counterparty.setCurrentExposureUsd(before.add(notional));
      notifications.add(
          new NotificationItem(
              nextId("NTF"),
              NotificationType.TRADE_CONFIRMED,
              "Trade booked for " + request.currencyPair() + " against " + counterparty.name(),
              now,
              true));
      recordAudit(
          "TRADE_BOOKED",
          "treasury-system",
          request.counterpartyId(),
          before.toPlainString(),
          counterparty.currentExposureUsd().toPlainString());
    }

    TradeRecord trade =
        new TradeRecord(
            nextId("TRD"),
            request.type(),
            request.currencyPair(),
            notional,
            request.counterpartyId(),
            request.valueDate(),
            status,
            now);
    trades.add(trade);
    return trade;
  }

  public ImportSummary importRates(RateImportRequest request) {
    if (request.quotes().isEmpty()) {
      throw new IllegalArgumentException("Rate import requires at least one quote");
    }

    int imported = 0;
    for (RateQuote quote : request.quotes()) {
      rateBook.add(quote);
      imported++;
    }
    trimRateHistory();

    Instant now = Instant.now(clock);
    notifications.add(
        new NotificationItem(
            nextId("NTF"),
            NotificationType.RATE_IMPORT,
            "Imported " + imported + " FX rate rows",
            now,
            true));
    recordAudit("RATE_IMPORT", "analyst", "FX rate sheet", null, String.valueOf(imported));
    return new ImportSummary(imported, rateBook.size());
  }

  public NotificationItem markNotificationRead(String id) {
    for (int i = 0; i < notifications.size(); i++) {
      NotificationItem item = notifications.get(i);
      if (item.id().equals(id)) {
        NotificationItem read = new NotificationItem(item.id(), item.type(), item.message(), item.createdAt(), false);
        notifications.set(i, read);
        recordAudit("NOTIFICATION_READ", "treasury-user", item.type().name(), "unread", "read");
        return read;
      }
    }
    throw new NoSuchElementException("Unknown notification " + id);
  }

  private void seedData() {
    counterparties.add(
        new CounterpartyState("CP-01", "Aurora Bank", true, bd("15000000"), bd("4300000")));
    counterparties.add(
        new CounterpartyState("CP-02", "Continental Clearing", true, bd("12000000"), bd("2500000")));
    counterparties.add(
        new CounterpartyState("CP-03", "Northstar Markets", true, bd("10000000"), bd("1850000")));
    counterparties.add(
        new CounterpartyState("CP-04", "Pacific Treasury Bank", false, bd("8000000"), bd("500000")));
    counterpartyIndex.putAll(
        counterparties.stream().collect(Collectors.toMap(CounterpartyState::id, state -> state)));

    positions.add(
        new PositionRecord("VaultFX Hong Kong", "HK-001", "EUR", LocalDate.now(clock).plusDays(1), bd("3250000")));
    positions.add(
        new PositionRecord("VaultFX London", "LDN-002", "USD", LocalDate.now(clock), bd("2100000")));
    positions.add(
        new PositionRecord("VaultFX Singapore", "SG-101", "JPY", LocalDate.now(clock).plusDays(2), bd("1750000")));
    positions.add(
        new PositionRecord("VaultFX New York", "NY-400", "GBP", LocalDate.now(clock).plusDays(1), bd("1580000")));

    trades.add(
        new TradeRecord(
            nextId("TRD"),
            com.vaultfx.domain.TradeType.SPOT,
            "EUR/USD",
            bd("750000"),
            "CP-01",
            LocalDate.now(clock).plusDays(2),
            TradeStatus.BOOKED,
            Instant.now(clock).minusSeconds(3600)));
    trades.add(
        new TradeRecord(
            nextId("TRD"),
            com.vaultfx.domain.TradeType.FORWARD,
            "GBP/USD",
            bd("6750000"),
            "CP-02",
            LocalDate.now(clock).plusDays(30),
            TradeStatus.PENDING_APPROVAL,
            Instant.now(clock).minusSeconds(1800)));

    notifications.add(
        new NotificationItem(
            nextId("NTF"),
            NotificationType.APPROVAL_REQUEST,
            "Review pending high-value forward with Continental Clearing",
            Instant.now(clock).minusSeconds(900),
            true));
    notifications.add(
        new NotificationItem(
            nextId("NTF"),
            NotificationType.RATE_IMPORT,
            "Yesterday's rate sheet imported successfully",
            Instant.now(clock).minusSeconds(1200),
            false));

    auditTrail.add(
        new AuditEvent(
            nextId("AUD"),
            "SYSTEM_STARTUP",
            "system",
            "Treasury engine seeded",
            Instant.now(clock).minusSeconds(1800),
            null,
            "ready"));

    rateBook.add(new RateQuote("EUR/USD", "1W", bd("1.0820"), bd("1.0830"), bd("1.0825"), LocalDate.now(clock)));
    rateBook.add(new RateQuote("GBP/USD", "1M", bd("1.2710"), bd("1.2722"), bd("1.2716"), LocalDate.now(clock)));
    rateBook.add(new RateQuote("USD/JPY", "3M", bd("156.10"), bd("156.22"), bd("156.16"), LocalDate.now(clock)));
    rateBook.add(new RateQuote("USD/CHF", "6M", bd("0.9020"), bd("0.9030"), bd("0.9025"), LocalDate.now(clock)));
  }

  private void trimRateHistory() {
    if (rateBook.size() <= 90) {
      return;
    }
    rateBook.sort(Comparator.comparing(RateQuote::effectiveDate));
    while (rateBook.size() > 90) {
      rateBook.remove(0);
    }
  }

  private void recordAudit(String action, String actor, String subject, String previousValue, String newValue) {
    auditTrail.add(
        new AuditEvent(nextId("AUD"), action, actor, subject, Instant.now(clock), previousValue, newValue));
  }

  private static BigDecimal bd(String value) {
    return new BigDecimal(value);
  }

  private static BigDecimal scale(BigDecimal value) {
    return value.setScale(2, RoundingMode.HALF_UP);
  }

  private String nextId(String prefix) {
    return prefix + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
  }

  private static final class CounterpartyState {
    private final String id;
    private final String name;
    private final boolean active;
    private final BigDecimal exposureLimitUsd;
    private BigDecimal currentExposureUsd;

    private CounterpartyState(String id, String name, boolean active, BigDecimal exposureLimitUsd, BigDecimal currentExposureUsd) {
      this.id = id;
      this.name = name;
      this.active = active;
      this.exposureLimitUsd = exposureLimitUsd.setScale(2, RoundingMode.HALF_UP);
      this.currentExposureUsd = currentExposureUsd.setScale(2, RoundingMode.HALF_UP);
    }

    private String id() {
      return id;
    }

    private String name() {
      return name;
    }

    private boolean active() {
      return active;
    }

    private BigDecimal exposureLimitUsd() {
      return exposureLimitUsd;
    }

    private BigDecimal currentExposureUsd() {
      return currentExposureUsd;
    }

    private void setCurrentExposureUsd(BigDecimal value) {
      currentExposureUsd = value.setScale(2, RoundingMode.HALF_UP);
    }
  }
}
