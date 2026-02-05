package com.demo.vcp.cards.dto;

import jakarta.validation.constraints.NotBlank;

public record UpdateCardStatusRequest(
    @NotBlank String status
) {}
