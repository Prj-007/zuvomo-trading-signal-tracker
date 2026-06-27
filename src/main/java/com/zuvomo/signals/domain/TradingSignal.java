package com.zuvomo.signals.domain;

import java.math.BigDecimal;
import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(
        name = "trading_signals",
        indexes = {
                @Index(name = "idx_trading_signals_status", columnList = "status"),
                @Index(name = "idx_trading_signals_symbol_status", columnList = "symbol,status"),
                @Index(name = "idx_trading_signals_created_at", columnList = "created_at")
        }
)
public class TradingSignal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 20)
    private String symbol;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 4)
    private Direction direction;

    @Column(name = "entry_price", nullable = false, precision = 19, scale = 8)
    private BigDecimal entryPrice;

    @Column(name = "stop_loss", nullable = false, precision = 19, scale = 8)
    private BigDecimal stopLoss;

    @Column(name = "target_price", nullable = false, precision = 19, scale = 8)
    private BigDecimal targetPrice;

    @Column(name = "entry_time", nullable = false)
    private Instant entryTime;

    @Column(name = "expiry_time", nullable = false)
    private Instant expiryTime;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SignalStatus status = SignalStatus.OPEN;

    @Column(name = "realized_roi", precision = 10, scale = 2)
    private BigDecimal realizedRoi;

    protected TradingSignal() {
    }

    public TradingSignal(
            String symbol,
            Direction direction,
            BigDecimal entryPrice,
            BigDecimal stopLoss,
            BigDecimal targetPrice,
            Instant entryTime,
            Instant expiryTime
    ) {
        this.symbol = symbol;
        this.direction = direction;
        this.entryPrice = entryPrice;
        this.stopLoss = stopLoss;
        this.targetPrice = targetPrice;
        this.entryTime = entryTime;
        this.expiryTime = expiryTime;
        this.status = SignalStatus.OPEN;
    }

    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
        if (status == null) {
            status = SignalStatus.OPEN;
        }
    }

    public Long getId() {
        return id;
    }

    public String getSymbol() {
        return symbol;
    }

    public Direction getDirection() {
        return direction;
    }

    public BigDecimal getEntryPrice() {
        return entryPrice;
    }

    public BigDecimal getStopLoss() {
        return stopLoss;
    }

    public BigDecimal getTargetPrice() {
        return targetPrice;
    }

    public Instant getEntryTime() {
        return entryTime;
    }

    public Instant getExpiryTime() {
        return expiryTime;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public SignalStatus getStatus() {
        return status;
    }

    public BigDecimal getRealizedRoi() {
        return realizedRoi;
    }

    public void setStatus(SignalStatus status) {
        this.status = status;
    }

    public void setRealizedRoi(BigDecimal realizedRoi) {
        this.realizedRoi = realizedRoi;
    }
}
