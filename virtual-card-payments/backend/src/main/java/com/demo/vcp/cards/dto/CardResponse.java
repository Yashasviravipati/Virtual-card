package com.demo.vcp.cards.dto;

import java.math.BigDecimal;

public record CardResponse(
    Long id,
    String cardToken,
    String last4,
    Integer expiryMonth,
    Integer expiryYear,
    String status,
    BigDecimal limitDaily,
    BigDecimal limitMonthly,
    String merchantLock
) {}
