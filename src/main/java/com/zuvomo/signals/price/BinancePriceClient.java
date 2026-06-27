package com.zuvomo.signals.price;

import java.math.BigDecimal;

import com.zuvomo.signals.exception.ExternalPriceException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

@Component
public class BinancePriceClient implements PriceClient {

    private final RestClient restClient;

    public BinancePriceClient(RestClient.Builder restClientBuilder, @Value("${binance.base-url}") String baseUrl) {
        this.restClient = restClientBuilder.baseUrl(baseUrl).build();
    }

    @Override
    public BigDecimal getCurrentPrice(String symbol) {
        try {
            BinanceTickerPriceResponse response = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/v3/ticker/price")
                            .queryParam("symbol", symbol)
                            .build())
                    .retrieve()
                    .body(BinanceTickerPriceResponse.class);

            if (response == null || response.price() == null) {
                throw new ExternalPriceException("Binance returned an empty price response for " + symbol);
            }
            return new BigDecimal(response.price());
        } catch (RestClientResponseException exception) {
            throw new ExternalPriceException(
                    "Binance rejected price lookup for " + symbol + " with status " + exception.getStatusCode(),
                    exception
            );
        } catch (RestClientException | NumberFormatException exception) {
            throw new ExternalPriceException("Unable to fetch Binance price for " + symbol, exception);
        }
    }
}
