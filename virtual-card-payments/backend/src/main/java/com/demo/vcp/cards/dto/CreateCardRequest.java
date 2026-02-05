package com.demo.vcp.cards.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CreateCardRequest(
    @NotNull @DecimalMin(value = "1.00", message = "Daily limit must be >= 1") BigDecimal limitDaily,
    @NotNull @DecimalMin(value = "1.00", message = "Monthly limit must be >= 1") BigDecimal limitMonthly,
    String merchantLock
) {}
