package com.aworko.server.work.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.OffsetDateTime;

public record SourceDocumentResponse(
        String attachmentId,
        String docId,
        String docType,
        String version,
        String grade,
        @Schema(description = "올린 파일 이름(시드 자료는 생략)") String fileName,
        String contentType,
        @Schema(description = "원본 파일 크기(바이트)") Long sizeBytes,
        @Schema(description = "꺼낸 텍스트 글자 수") int length,
        @Schema(description = "텍스트를 꺼냈는지. false면 AI·평가가 이 자료 내용을 읽지 못한다(이미지·HWP 등)")
        boolean textExtracted,
        OffsetDateTime uploadedAt) {
}
