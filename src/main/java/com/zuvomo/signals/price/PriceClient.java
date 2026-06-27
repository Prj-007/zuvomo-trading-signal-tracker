package com.zuvomo.signals.price;

import java.math.BigDecimal;

public interface PriceClient {

    BigDecimal getCurrentPrice(String symbol);
}
