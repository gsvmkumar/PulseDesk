package com.pulsedesk.dto.response;

import java.time.LocalDateTime;
import java.util.UUID;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CommentResponse {

    private UUID id;
    private UUID ticketId;
    private UUID authorId;
    private String authorName;
    private String content;
    private boolean internal;
    private LocalDateTime createdAt;
}
