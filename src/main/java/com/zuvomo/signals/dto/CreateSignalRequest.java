package com.zuvomo.signals.dto;

import java.math.BigDecimal;
import java.time.Instant;

import com.zuvomo.signals.domain.Direction;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record CreateSignalRequest(
        @NotBlank
        @Pattern(regexp = "^[A-Z0-9]{5,20}$", message = "symbol must be uppercase alphanumeric, for example BTCUSDT")
        String symbol,

        @NotNull
        Direction direction,

        @NotNull
        @DecimalMin(value = "0.00000001", message = "entryPrice must be greater than zero")
        BigDecimal entryPrice,

        @NotNull
        @DecimalMin(value = "0.00000001", message = "stopLoss must be greater than zero")
        BigDecimal stopLoss,

        @NotNull
        @DecimalMin(value = "0.00000001", message = "targetPrice must be greater than zero")
        BigDecimal targetPrice,

        @NotNull
        Instant entryTime,

        @NotNull
        Instant expiryTime
) {
}
