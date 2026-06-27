package com.zuvomo.signals.service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

import com.zuvomo.signals.domain.Direction;
import com.zuvomo.signals.dto.CreateSignalRequest;
import com.zuvomo.signals.exception.BusinessValidationException;

import org.springframework.stereotype.Service;

@Service
public class SignalValidationService {

    private static final Duration MAX_ENTRY_TIME_IN_PAST = Duration.ofHours(24);

    private final Clock clock;

    public SignalValidationService(Clock clock) {
        this.clock = clock;
    }

    public void validateForCreate(CreateSignalRequest request) {
        validateDirectionPrices(request);
        validateTimes(request.entryTime(), request.expiryTime());
    }

    private void validateDirectionPrices(CreateSignalRequest request) {
        if (request.direction() == Direction.BUY) {
            if (request.stopLoss().compareTo(request.entryPrice()) >= 0) {
                throw new BusinessValidationException("For BUY signals, stopLoss must be less than entryPrice");
            }
            if (request.targetPrice().compareTo(request.entryPrice()) <= 0) {
                throw new BusinessValidationException("For BUY signals, targetPrice must be greater than entryPrice");
            }
            return;
        }

        if (request.stopLoss().compareTo(request.entryPrice()) <= 0) {
            throw new BusinessValidationException("For SELL signals, stopLoss must be greater than entryPrice");
        }
        if (request.targetPrice().compareTo(request.entryPrice()) >= 0) {
            throw new BusinessValidationException("For SELL signals, targetPrice must be less than entryPrice");
        }
    }

    private void validateTimes(Instant entryTime, Instant expiryTime) {
        if (!expiryTime.isAfter(entryTime)) {
            throw new BusinessValidationException("expiryTime must be after entryTime");
        }

        Instant earliestAllowedEntryTime = clock.instant().minus(MAX_ENTRY_TIME_IN_PAST);
        if (entryTime.isBefore(earliestAllowedEntryTime)) {
            throw new BusinessValidationException("entryTime can be at most 24 hours in the past");
        }
    }
}
