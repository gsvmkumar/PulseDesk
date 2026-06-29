package com.pulsedesk.controller;

import com.pulsedesk.dto.request.CreateSLAPolicyRequest;
import com.pulsedesk.dto.request.UpdateSLAPolicyRequest;
import com.pulsedesk.dto.response.SLAPolicyResponse;
import com.pulsedesk.service.SLAPolicyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/sla-policies")
@RequiredArgsConstructor
@Tag(name = "SLA Policies")
@PreAuthorize("hasRole('ADMIN')")
public class SLAPolicyController {

    private final SLAPolicyService slaPolicyService;

    @GetMapping
    @Operation(summary = "List SLA policies")
    public Page<SLAPolicyResponse> getPolicies(@PageableDefault(size = 20) Pageable pageable) {
        return slaPolicyService.getPolicies(pageable);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create SLA policy")
    public SLAPolicyResponse createPolicy(@Valid @RequestBody CreateSLAPolicyRequest request) {
        return slaPolicyService.createPolicy(request);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update SLA policy")
    public SLAPolicyResponse updatePolicy(@PathVariable UUID id, @Valid @RequestBody UpdateSLAPolicyRequest request) {
        return slaPolicyService.updatePolicy(id, request);
    }
}
