package com.zuvomo.signals.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import com.zuvomo.signals.domain.Direction;
import com.zuvomo.signals.domain.SignalStatus;
import com.zuvomo.signals.domain.TradingSignal;
import com.zuvomo.signals.price.PriceClient;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

class SignalStatusServiceTest {

    private static final Instant NOW = Instant.parse("2026-06-27T10:00:00Z");

    private PriceClient priceClient;
    private SignalStatusService statusService;

    @BeforeEach
    void setUp() {
        priceClient = Mockito.mock(PriceClient.class);
        statusService = new SignalStatusService(
                priceClient,
                Clock.fixed(NOW, ZoneOffset.UTC),
                new RoiCalculator()
        );
    }

    @Test
    void buyTargetHitIsFinalAndCalculatesRoi() {
        TradingSignal signal = buySignal();
        when(priceClient.getCurrentPrice("BTCUSDT")).thenReturn(new BigDecimal("121"));

        statusService.refreshStatus(signal);

        assertThat(signal.getStatus()).isEqualTo(SignalStatus.TARGET_HIT);
        assertThat(signal.getRealizedRoi()).isEqualByComparingTo("21.00");
    }

    @Test
    void buyStopLossHitIsFinalAndCalculatesRoi() {
        TradingSignal signal = buySignal();
        when(priceClient.getCurrentPrice("BTCUSDT")).thenReturn(new BigDecimal("89"));

        statusService.refreshStatus(signal);

        assertThat(signal.getStatus()).isEqualTo(SignalStatus.STOPLOSS_HIT);
        assertThat(signal.getRealizedRoi()).isEqualByComparingTo("-11.00");
    }

    @Test
    void sellTargetHitIsFinalAndCalculatesRoi() {
        TradingSignal signal = sellSignal();
        when(priceClient.getCurrentPrice("BTCUSDT")).thenReturn(new BigDecimal("79"));

        statusService.refreshStatus(signal);

        assertThat(signal.getStatus()).isEqualTo(SignalStatus.TARGET_HIT);
        assertThat(signal.getRealizedRoi()).isEqualByComparingTo("21.00");
    }

    @Test
    void sellStopLossHitIsFinalAndCalculatesRoi() {
        TradingSignal signal = sellSignal();
        when(priceClient.getCurrentPrice("BTCUSDT")).thenReturn(new BigDecimal("111"));

        statusService.refreshStatus(signal);

        assertThat(signal.getStatus()).isEqualTo(SignalStatus.STOPLOSS_HIT);
        assertThat(signal.getRealizedRoi()).isEqualByComparingTo("-11.00");
    }

    @Test
    void openSignalRemainsOpenWhenNoThresholdIsHit() {
        TradingSignal signal = buySignal();
        when(priceClient.getCurrentPrice("BTCUSDT")).thenReturn(new BigDecimal("105"));

        statusService.refreshStatus(signal);

        assertThat(signal.getStatus()).isEqualTo(SignalStatus.OPEN);
        assertThat(signal.getRealizedRoi()).isNull();
    }

    @Test
    void expiredSignalDoesNotFetchPrice() {
        TradingSignal signal = new TradingSignal(
                "BTCUSDT",
                Direction.BUY,
                new BigDecimal("100"),
                new BigDecimal("90"),
                new BigDecimal("120"),
                NOW.minusSeconds(7200),
                NOW.minusSeconds(60)
        );

        statusService.refreshStatus(signal);

        assertThat(signal.getStatus()).isEqualTo(SignalStatus.EXPIRED);
        assertThat(signal.getRealizedRoi()).isNull();
        verify(priceClient, never()).getCurrentPrice("BTCUSDT");
    }

    @Test
    void finalSignalNeverTransitionsAgain() {
        TradingSignal signal = buySignal();
        signal.setStatus(SignalStatus.TARGET_HIT);
        signal.setRealizedRoi(new BigDecimal("20.00"));

        statusService.refreshStatus(signal);

        assertThat(signal.getStatus()).isEqualTo(SignalStatus.TARGET_HIT);
        assertThat(signal.getRealizedRoi()).isEqualByComparingTo("20.00");
        verify(priceClient, never()).getCurrentPrice("BTCUSDT");
    }

    private TradingSignal buySignal() {
        return new TradingSignal(
                "BTCUSDT",
                Direction.BUY,
                new BigDecimal("100"),
                new BigDecimal("90"),
                new BigDecimal("120"),
                NOW.minusSeconds(60),
                NOW.plusSeconds(3600)
        );
    }

    private TradingSignal sellSignal() {
        return new TradingSignal(
                "BTCUSDT",
                Direction.SELL,
                new BigDecimal("100"),
                new BigDecimal("110"),
                new BigDecimal("80"),
                NOW.minusSeconds(60),
                NOW.plusSeconds(3600)
        );
    }
}
