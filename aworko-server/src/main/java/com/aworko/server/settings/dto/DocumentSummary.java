package com.aworko.server.settings.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;

/** 사내 자료(제품 설명서·가격표·내규 등). 본문은 내보내지 않는다 */
public record DocumentSummary(
        String docId,
        String version,
        String title,
        @Schema(description = "references | policies. 기밀(색인 금지) 자료는 생략") String collection,
        String grade,
        @Schema(description = "현행 | 폐기 | 초안") String status,
        LocalDate effectiveFrom,
        String sourceFile,
        @Schema(description = "검색 색인 대상. false = 기밀(정책 검사에만 사용)") boolean indexed) {
}
