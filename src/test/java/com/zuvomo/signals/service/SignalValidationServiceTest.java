package com.zuvomo.signals.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import com.zuvomo.signals.domain.Direction;
import com.zuvomo.signals.dto.CreateSignalRequest;
import com.zuvomo.signals.exception.BusinessValidationException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SignalValidationServiceTest {

    private static final Instant NOW = Instant.parse("2026-06-27T10:00:00Z");

    private SignalValidationService validationService;

    @BeforeEach
    void setUp() {
        validationService = new SignalValidationService(Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    void acceptsValidBuySignal() {
        CreateSignalRequest request = request(Direction.BUY, "100", "90", "120", NOW, NOW.plusSeconds(3600));

        assertDoesNotThrow(() -> validationService.validateForCreate(request));
    }

    @Test
    void rejectsBuySignalWhenStopLossIsNotBelowEntry() {
        CreateSignalRequest request = request(Direction.BUY, "100", "100", "120", NOW, NOW.plusSeconds(3600));

        assertThrows(BusinessValidationException.class, () -> validationService.validateForCreate(request));
    }

    @Test
    void rejectsBuySignalWhenTargetIsNotAboveEntry() {
        CreateSignalRequest request = request(Direction.BUY, "100", "90", "100", NOW, NOW.plusSeconds(3600));

        assertThrows(BusinessValidationException.class, () -> validationService.validateForCreate(request));
    }

    @Test
    void acceptsValidSellSignal() {
        CreateSignalRequest request = request(Direction.SELL, "100", "110", "80", NOW, NOW.plusSeconds(3600));

        assertDoesNotThrow(() -> validationService.validateForCreate(request));
    }

    @Test
    void rejectsSellSignalWhenStopLossIsNotAboveEntry() {
        CreateSignalRequest request = request(Direction.SELL, "100", "100", "80", NOW, NOW.plusSeconds(3600));

        assertThrows(BusinessValidationException.class, () -> validationService.validateForCreate(request));
    }

    @Test
    void rejectsSellSignalWhenTargetIsNotBelowEntry() {
        CreateSignalRequest request = request(Direction.SELL, "100", "110", "100", NOW, NOW.plusSeconds(3600));

        assertThrows(BusinessValidationException.class, () -> validationService.validateForCreate(request));
    }

    @Test
    void rejectsExpiryTimeBeforeEntryTime() {
        CreateSignalRequest request = request(Direction.BUY, "100", "90", "120", NOW, NOW.minusSeconds(1));

        assertThrows(BusinessValidationException.class, () -> validationService.validateForCreate(request));
    }

    @Test
    void allowsEntryTimeUpToTwentyFourHoursInPast() {
        CreateSignalRequest request = request(Direction.BUY, "100", "90", "120", NOW.minusSeconds(86_400), NOW.plusSeconds(3600));

        assertDoesNotThrow(() -> validationService.validateForCreate(request));
    }

    @Test
    void rejectsEntryTimeOlderThanTwentyFourHours() {
        CreateSignalRequest request = request(Direction.BUY, "100", "90", "120", NOW.minusSeconds(86_401), NOW.plusSeconds(3600));

        assertThrows(BusinessValidationException.class, () -> validationService.validateForCreate(request));
    }

    private CreateSignalRequest request(
            Direction direction,
            String entry,
            String stop,
            String target,
            Instant entryTime,
            Instant expiryTime
    ) {
        return new CreateSignalRequest(
                "BTCUSDT",
                direction,
                new BigDecimal(entry),
                new BigDecimal(stop),
                new BigDecimal(target),
                entryTime,
                expiryTime
        );
    }
}
