package com.aworko.server.work.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.OffsetDateTime;

public record WorkSummary(
        String workId,
        String title,
        String workType,
        String workTypeLabel,
        @Schema(description = "프론트 유형 키 rfp | proposal | quote | reply") String typeKey,
        @Schema(description = "고객 미지정이면 생략") String customerName,
        String employeeId,
        String employeeName,
        @Schema(description = "work_cases.status (in_progress | completed)") String status,
        @Schema(description = "화면 표시 단계: 작성 중 | 평가 대기 | 평가 중 | 확인 대기 | 검토 중 | 확정 | 자료 보류 | 평가 실패") String stage,
        @Schema(description = "최근 평가 건") String evaluationId,
        @Schema(description = "최근 평가 상태") String evaluationStatus,
        @Schema(description = "최근 산출물 버전") String artifactVersion,
        @Schema(description = "생성·대화·산출물 저장·평가 중 가장 최근 시각") OffsetDateTime updatedAt) {
}
