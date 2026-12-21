package com.aworko.server.settings.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;

public record RubricSummary(
        String docId,
        String version,
        String workType,
        String workTypeLabel,
        String title,
        @Schema(description = "현행 | 폐기 | 초안") String status,
        LocalDate effectiveFrom,
        @Schema(description = "평가 항목 수") int itemCount,
        @Schema(description = "만든 곳·승인 기록. 초안이면 '평가 기준 생성 Agent' 또는 '관리자 수정 초안(이름)'") String note) {
}
