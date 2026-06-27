package com.zuvomo.signals.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import com.zuvomo.signals.domain.Direction;

import org.junit.jupiter.api.Test;

class RoiCalculatorTest {

    private final RoiCalculator calculator = new RoiCalculator();

    @Test
    void calculatesBuyRoi() {
        BigDecimal roi = calculator.calculate(Direction.BUY, new BigDecimal("100"), new BigDecimal("125"));

        assertThat(roi).isEqualByComparingTo("25.00");
    }

    @Test
    void calculatesSellRoi() {
        BigDecimal roi = calculator.calculate(Direction.SELL, new BigDecimal("100"), new BigDecimal("75"));

        assertThat(roi).isEqualByComparingTo("25.00");
    }

    @Test
    void roundsToTwoDecimals() {
        BigDecimal roi = calculator.calculate(Direction.BUY, new BigDecimal("300"), new BigDecimal("310"));

        assertThat(roi).isEqualByComparingTo("3.33");
    }
}
