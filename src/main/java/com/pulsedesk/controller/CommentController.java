package com.pulsedesk.controller;

import com.pulsedesk.dto.request.AddCommentRequest;
import com.pulsedesk.dto.response.CommentResponse;
import com.pulsedesk.service.CommentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tickets/{ticketId}/comments")
@RequiredArgsConstructor
@Tag(name = "Comments")
@PreAuthorize("hasAnyRole('ADMIN','AGENT','CUSTOMER')")
public class CommentController {

    private final CommentService commentService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Add comment")
    public CommentResponse addComment(@PathVariable UUID ticketId, @Valid @RequestBody AddCommentRequest request) {
        return commentService.addComment(ticketId, request);
    }

    @GetMapping
    @Operation(summary = "List comments for ticket")
    public List<CommentResponse> getComments(@PathVariable UUID ticketId) {
        return commentService.getComments(ticketId);
    }
}
