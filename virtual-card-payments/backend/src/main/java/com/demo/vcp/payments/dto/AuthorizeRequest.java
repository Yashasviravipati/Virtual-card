package com.demo.vcp.payments.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record AuthorizeRequest(
    @NotBlank String cardToken,
    @NotNull Long merchantId,
    @NotNull @DecimalMin(value = "0.01", message = "Amount must be > 0") BigDecimal amount,
    String currency
) {}
