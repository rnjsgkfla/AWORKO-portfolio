package com.aworko.server.evaluation.dto;

import com.fasterxml.jackson.databind.JsonNode;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.OffsetDateTime;

/** 팀장에게 배정된 검토 건 목록의 한 행 */
public record ReviewSummary(
        String reviewRequestId,
        String evaluationId,
        String taskId,
        @Schema(nullable = true) String taskTitle,
        @Schema(nullable = true) String workType,
        @Schema(description = "업무 유형 이름", nullable = true) String workTypeLabel,
        @Schema(description = "검토 대상 직원 ID") String employeeId,
        @Schema(description = "검토 대상 직원 이름", nullable = true) String employeeName,
        @Schema(description = "검토 대상 항목") JsonNode targetItems,
        @Schema(description = "이의 제기 또는 채점 불일치 사유") String reason,
        @Schema(description = "평가 상태. 검토 대기면 처리할 건") String status,
        String displayStatus,
        OffsetDateTime submittedAt) {
}
