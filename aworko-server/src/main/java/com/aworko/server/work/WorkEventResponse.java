package com.aworko.server.work;

import io.swagger.v3.oas.annotations.media.Schema;

public record WorkEventResponse(
        String evaluationId,
        @Schema(description = "false면 같은 완료 이벤트로 이미 만들어진 평가 건") boolean created,
        String status) {
}
