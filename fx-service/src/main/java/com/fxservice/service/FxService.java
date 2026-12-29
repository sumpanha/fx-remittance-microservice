package com.fxservice.service;

import com.fxservice.dto.request.QuoteRequest;
import com.fxservice.dto.response.QuoteResponse;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public interface FxService {

    Map<String, BigDecimal> getAllRates();
    QuoteResponse createQuote(QuoteRequest request);
    Optional<QuoteResponse> getQuote(UUID quoteId);
}
