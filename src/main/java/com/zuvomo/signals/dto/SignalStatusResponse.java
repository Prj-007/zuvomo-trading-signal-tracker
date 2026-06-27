package com.zuvomo.signals.dto;

import java.math.BigDecimal;

import com.zuvomo.signals.domain.SignalStatus;
import com.zuvomo.signals.domain.TradingSignal;

public record SignalStatusResponse(
        Long id,
        String symbol,
        SignalStatus status,
        BigDecimal realizedRoi
) {
    public static SignalStatusResponse from(TradingSignal signal) {
        return new SignalStatusResponse(
                signal.getId(),
                signal.getSymbol(),
                signal.getStatus(),
                signal.getRealizedRoi()
        );
    }
}
