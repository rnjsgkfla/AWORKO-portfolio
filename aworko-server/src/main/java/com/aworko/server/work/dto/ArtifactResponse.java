package com.aworko.server.work.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.OffsetDateTime;

public record ArtifactResponse(
        String artifactId,
        String version,
        @Schema(description = "ai_draft | employee") String author,
        OffsetDateTime savedAt,
        @Schema(description = "본문. 담당자 본인은 원문, 팀장은 마스킹본") String content) {
}
