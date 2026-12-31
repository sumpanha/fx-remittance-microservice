package com.fxservice.service.impl;

import com.fxservice.dto.request.QuoteRequest;
import com.fxservice.dto.response.QuoteResponse;
import com.fxservice.service.FxService;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;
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

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    public FxServiceImpl(StringRedisTemplate redisTemplate, ObjectMapper objectMapper){
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }
    @Override
    public Map<String, BigDecimal> getAllRates() {
        return BASE_RATES;
    }

    @Override
    public QuoteResponse createQuote(QuoteRequest request) {
        String from = request.fromCurrency().toUpperCase();
        String to = request.toCurrency().toUpperCase();
        String pair = from + "_" + to;

        BigDecimal rate = BASE_RATES.get(pair);
        if(rate == null){
            throw new IllegalArgumentException("Unsupported currency pair: " + pair);
        }

        UUID quoteId = UUID.randomUUID();
        BigDecimal targetAmount = request.amount().multiply(rate).setScale(4, RoundingMode.HALF_UP);
        Instant expiredAt = Instant.now().plus(QUOTE_TTL);

        QuoteResponse quote = new QuoteResponse(
                quoteId, from, to, rate, request.amount(), targetAmount, expiredAt
        );

        try {
            String json = objectMapper.writeValueAsString(quote);
            redisTemplate.opsForValue().set(QUOTE_KEY_PREFIX + quoteId, json, QUOTE_TTL);
        }catch (Exception e) {
            throw new IllegalStateException("Failed to cache quote in Redis", e);
        }
        return quote;
    }

    @Override
    public Optional<QuoteResponse> getQuote(UUID quoteId) {
        String json = redisTemplate.opsForValue().get(QUOTE_KEY_PREFIX + quoteId);
        if(json == null){
            return Optional.empty();
        }
        try {
            return Optional.of(objectMapper.readValue(json, QuoteResponse.class));
        }catch (Exception e){
            throw new IllegalStateException("Failed to deserialized cached quote", e);
        }
    }
}
