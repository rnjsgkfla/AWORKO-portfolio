package com.aworko.server.work.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record CustomerResponse(
        String customerId,
        String name) {
}
