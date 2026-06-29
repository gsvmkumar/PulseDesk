package com.pulsedesk.service;

import com.pulsedesk.aop.Auditable;
import com.pulsedesk.dto.request.AddCommentRequest;
import com.pulsedesk.dto.response.CommentResponse;
import com.pulsedesk.entity.Comment;
import com.pulsedesk.entity.Ticket;
import com.pulsedesk.entity.User;
import com.pulsedesk.enums.Role;
import com.pulsedesk.exception.BadRequestException;
import com.pulsedesk.repository.CommentRepository;
import com.pulsedesk.repository.UserRepository;
import com.pulsedesk.security.SecurityUtils;
import com.pulsedesk.security.UserPrincipal;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;
    private final UserRepository userRepository;
    private final TicketService ticketService;

    @Auditable(action = "COMMENT_ADDED")
    @Transactional
    public CommentResponse addComment(UUID ticketId, AddCommentRequest request) {
        UserPrincipal principal = SecurityUtils.currentUser();
        Ticket ticket = ticketService.getAccessibleTicket(ticketId);
        if (principal.getRole() == Role.CUSTOMER && request.isInternal()) {
            throw new BadRequestException("Customers cannot add internal comments");
        }
        User author = userRepository.findByIdAndTenantId(principal.getUserId(), principal.getTenantId())
                .orElseThrow(() -> new BadRequestException("Author not found"));
        Comment comment = new Comment();
        comment.setTenantId(principal.getTenantId());
        comment.setTicket(ticket);
        comment.setAuthor(author);
        comment.setContent(request.getContent());
        comment.setInternal(request.isInternal());
        return toResponse(commentRepository.save(comment));
    }

    public List<CommentResponse> getComments(UUID ticketId) {
        Ticket ticket = ticketService.getAccessibleTicket(ticketId);
        UserPrincipal principal = SecurityUtils.currentUser();
        List<Comment> comments = principal.getRole() == Role.CUSTOMER
                ? commentRepository.findByTenantIdAndTicket_IdAndIsInternalFalseOrderByCreatedAtAsc(ticket.getTenantId(), ticketId)
                : commentRepository.findByTenantIdAndTicket_IdOrderByCreatedAtAsc(ticket.getTenantId(), ticketId);
        return comments.stream().map(this::toResponse).toList();
    }

    private CommentResponse toResponse(Comment comment) {
        return CommentResponse.builder()
                .id(comment.getId())
                .ticketId(comment.getTicket().getId())
                .authorId(comment.getAuthor().getId())
                .authorName(comment.getAuthor().getName())
                .content(comment.getContent())
                .internal(comment.isInternal())
                .createdAt(comment.getCreatedAt())
                .build();
    }
}
