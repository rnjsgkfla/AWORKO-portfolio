package com.aworko.server.aggregation.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record ApproveRequest(
        @Schema(description = "승인할 업무 유형") @NotBlank String workType,
        @NotNull LocalDate from,
        @NotNull LocalDate to) {
}
