package com.fxservice.service.impl;

import com.fxservice.dto.request.QuoteRequest;
import com.fxservice.dto.response.QuoteResponse;
import com.fxservice.service.FxService;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
public class FxServiceImpl implements FxService {


    private static final Duration QUOTE_TTL = Duration.ofSeconds(60);
    private static final String QUOTE_KEY_PREFIX = "dx:quote:";

    // Static reference rates for local dev
    private static final Map<String, BigDecimal> BASE_RATES = Map.of(
            "USSD_KHR", new BigDecimal("4050.0000"),
            "KHR_USD", new BigDecimal("0.0002491"),
            "USD_EUR", new BigDecimal("0.9200"),
            "EUR_USD", new BigDecimal("1.0870"),
            "USD_THB", new BigDecimal("35.5000"),
            "THB_USD", new BigDecimal("0.028169")
    );

    private final StringRedisTemplate stringRedisTemplate;
    private final ObjectMapper objectMapper;

    public FxServiceImpl(StringRedisTemplate redisTemplate, ObjectMapper objectMapper){
        this.stringRedisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }
    @Override
    public Map<String, BigDecimal> getAllRates() {
        return BASE_RATES;
    }

    @Override
    public QuoteResponse createQuote(QuoteRequest request) {
        return null;
    }

    @Override
    public Optional<QuoteResponse> getQuote(UUID quoteId) {
        return Optional.empty();
    }
}
