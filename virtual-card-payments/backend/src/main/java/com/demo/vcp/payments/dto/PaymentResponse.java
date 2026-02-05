package com.demo.vcp.payments.dto;

import java.math.BigDecimal;

public record PaymentResponse(
    Long transactionId,
    String type,
    String status,
    String declineReason,
    BigDecimal amount,
    String currency
) {}
