package com.aworko.server.work.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/** 업무에 지정되었거나(attached) AI가 참고한(accessed) 사내 자료 */
public record InternalReference(
        String docId,
        String version,
        String title,
        @Schema(description = "attached | accessed") String source) {
}
