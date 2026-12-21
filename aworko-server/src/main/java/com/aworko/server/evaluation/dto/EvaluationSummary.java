package com.aworko.server.evaluation.dto;

import com.aworko.server.evaluation.Evaluation;
import com.aworko.server.work.WorkCase;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.OffsetDateTime;

public record EvaluationSummary(
        String evaluationId,
        @Schema(description = "업무 ID") String taskId,
        @Schema(description = "업무 제목", nullable = true) String taskTitle,
        @Schema(description = "rfp_analysis | proposal | quote | inquiry_reply", nullable = true) String workType,
        @Schema(description = "업무 유형 이름", nullable = true) String workTypeName,
        String artifactVersion,
        String rubricVersion,
        @Schema(description = "DB 상태(10단계)") String status,
        @Schema(description = "화면 표시 상태: 평가 중 | 확인 대기 | 검토 중 | 확정 | 보류 | 실패")
        String displayStatus,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt) {

    public static EvaluationSummary of(Evaluation e, WorkCase work) {
        return new EvaluationSummary(e.getEvaluationId(), e.getWorkId(),
                work == null ? null : work.getTitle(),
                work == null || work.getWorkType() == null ? null : work.getWorkType().getCode(),
                work == null || work.getWorkType() == null ? null : work.getWorkType().getLabel(),
                e.getArtifactVersion(), e.getRubricVersion(), e.getStatus().getCode(), e.getStatus().displayLabel(),
                e.getCreatedAt(), e.getUpdatedAt());
    }
}
