package com.zuvomo.signals.service;

import java.math.BigDecimal;
import java.math.RoundingMode;

import com.zuvomo.signals.domain.Direction;

import org.springframework.stereotype.Component;

@Component
public class RoiCalculator {

    private static final BigDecimal ONE_HUNDRED = BigDecimal.valueOf(100);

    public BigDecimal calculate(Direction direction, BigDecimal entryPrice, BigDecimal currentPrice) {
        BigDecimal difference = direction == Direction.BUY
                ? currentPrice.subtract(entryPrice)
                : entryPrice.subtract(currentPrice);

        return difference
                .divide(entryPrice, 8, RoundingMode.HALF_UP)
                .multiply(ONE_HUNDRED)
                .setScale(2, RoundingMode.HALF_UP);
    }
}
