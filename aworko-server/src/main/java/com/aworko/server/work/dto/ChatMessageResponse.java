package com.aworko.server.work.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.OffsetDateTime;

/** messages 뷰(llm_exchanges를 펼친 것)의 한 줄 */
public record ChatMessageResponse(
        String messageId,
        int seq,
        @Schema(description = "user | assistant") String role,
        @Schema(description = "본문. 담당자 본인은 원문, 팀장은 마스킹본") String content,
        OffsetDateTime createdAt) {
}
