package com.zuvomo.signals.service;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;

import com.zuvomo.signals.domain.Direction;
import com.zuvomo.signals.domain.SignalStatus;
import com.zuvomo.signals.domain.TradingSignal;
import com.zuvomo.signals.price.PriceClient;

import org.springframework.stereotype.Service;

@Service
public class SignalStatusService {

    private final PriceClient priceClient;
    private final Clock clock;
    private final RoiCalculator roiCalculator;

    public SignalStatusService(PriceClient priceClient, Clock clock, RoiCalculator roiCalculator) {
        this.priceClient = priceClient;
        this.clock = clock;
        this.roiCalculator = roiCalculator;
    }

    public TradingSignal refreshStatus(TradingSignal signal) {
        if (signal.getStatus().isFinal()) {
            return signal;
        }

        Instant now = clock.instant();
        if (now.isAfter(signal.getExpiryTime())) {
            signal.setStatus(SignalStatus.EXPIRED);
            signal.setRealizedRoi(null);
            return signal;
        }

        BigDecimal currentPrice = priceClient.getCurrentPrice(signal.getSymbol());
        return evaluateWithPrice(signal, currentPrice, now);
    }

    public TradingSignal evaluateWithPrice(TradingSignal signal, BigDecimal currentPrice, Instant now) {
        if (signal.getStatus().isFinal()) {
            return signal;
        }

        if (now.isAfter(signal.getExpiryTime())) {
            signal.setStatus(SignalStatus.EXPIRED);
            signal.setRealizedRoi(null);
            return signal;
        }

        if (signal.getDirection() == Direction.BUY) {
            evaluateBuy(signal, currentPrice);
        } else {
            evaluateSell(signal, currentPrice);
        }
        return signal;
    }

    private void evaluateBuy(TradingSignal signal, BigDecimal currentPrice) {
        if (currentPrice.compareTo(signal.getTargetPrice()) >= 0) {
            markFinal(signal, SignalStatus.TARGET_HIT, currentPrice);
        } else if (currentPrice.compareTo(signal.getStopLoss()) <= 0) {
            markFinal(signal, SignalStatus.STOPLOSS_HIT, currentPrice);
        }
    }

    private void evaluateSell(TradingSignal signal, BigDecimal currentPrice) {
        if (currentPrice.compareTo(signal.getTargetPrice()) <= 0) {
            markFinal(signal, SignalStatus.TARGET_HIT, currentPrice);
        } else if (currentPrice.compareTo(signal.getStopLoss()) >= 0) {
            markFinal(signal, SignalStatus.STOPLOSS_HIT, currentPrice);
        }
    }

    private void markFinal(TradingSignal signal, SignalStatus status, BigDecimal currentPrice) {
        signal.setStatus(status);
        signal.setRealizedRoi(roiCalculator.calculate(signal.getDirection(), signal.getEntryPrice(), currentPrice));
    }
}
