package com.example.approval.controller;

import com.example.approval.dto.common.ApiResponse;
import com.example.approval.dto.request.CreateRequestDto;
import com.example.approval.dto.request.DecisionRequestDto;
import com.example.approval.dto.request.RequestResponseDto;
import com.example.approval.mapper.DtoMapper;
import com.example.approval.model.enums.RequestStatus;
import com.example.approval.security.UserPrincipal;
import com.example.approval.service.RequestService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/certifications")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Certification Requests")
public class RequestController {

    private final RequestService service;

    public RequestController(RequestService service) {
        this.service = service;
    }

    /** APPLICANT: submit a new certification request (always created as PENDING). */
    @PostMapping
    @PreAuthorize("hasRole('APPLICANT')")
    public ResponseEntity<ApiResponse<RequestResponseDto>> submit(
            @Valid @RequestBody CreateRequestDto dto, @AuthenticationPrincipal UserPrincipal principal) {
        RequestResponseDto body = DtoMapper.request(service.submit(dto, principal));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Certification request submitted", body));
    }

    /** APPLICANT: list my own requests with their live status. */
    @GetMapping("/my")
    @PreAuthorize("hasRole('APPLICANT')")
    public ResponseEntity<ApiResponse<List<RequestResponseDto>>> mine(@AuthenticationPrincipal UserPrincipal principal) {
        List<RequestResponseDto> body = service.myRequests(principal).stream().map(DtoMapper::request).toList();
        return ResponseEntity.ok(ApiResponse.success("Your certification requests", body));
    }

    /** VERIFIER: list all requests, optionally filtered by ?status=PENDING|VERIFIED|REJECTED. */
    @GetMapping
    @PreAuthorize("hasRole('VERIFIER')")
    public ResponseEntity<ApiResponse<List<RequestResponseDto>>> all(@RequestParam(required = false) RequestStatus status) {
        List<RequestResponseDto> body = service.all(status).stream().map(DtoMapper::request).toList();
        return ResponseEntity.ok(ApiResponse.success("All certification requests", body));
    }

    /** Any logged-in user: one request. An APPLICANT can only open their own. */
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<RequestResponseDto>> get(
            @PathVariable String id, @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.success("Certification request",
                DtoMapper.request(service.getById(id, principal))));
    }

    /** VERIFIER: verify a PENDING request. A second attempt returns 409 Conflict. */
    @PatchMapping("/{id}/verify")
    @PreAuthorize("hasRole('VERIFIER')")
    public ResponseEntity<ApiResponse<RequestResponseDto>> verify(
            @PathVariable String id,
            @Valid @RequestBody(required = false) DecisionRequestDto dto,
            @AuthenticationPrincipal UserPrincipal principal) {
        String remarks = dto == null ? null : dto.remarks();
        return ResponseEntity.ok(ApiResponse.success("Certification request verified",
                DtoMapper.request(service.verify(id, remarks, principal))));
    }

    /** VERIFIER: reject a PENDING request (remarks required). A second attempt returns 409 Conflict. */
    @PatchMapping("/{id}/reject")
    @PreAuthorize("hasRole('VERIFIER')")
    public ResponseEntity<ApiResponse<RequestResponseDto>> reject(
            @PathVariable String id,
            @Valid @RequestBody(required = false) DecisionRequestDto dto,
            @AuthenticationPrincipal UserPrincipal principal) {
        String remarks = dto == null ? null : dto.remarks();
        return ResponseEntity.ok(ApiResponse.success("Certification request rejected",
                DtoMapper.request(service.reject(id, remarks, principal))));
    }
}
