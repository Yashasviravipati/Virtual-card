package com.demo.vcp.common;

import java.time.Instant;

public record ApiError(
    Instant timestamp,
    String path,
    String errorCode,
    String message,
    String requestId
) {}
