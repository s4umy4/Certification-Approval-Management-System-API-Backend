package com.example.approval.dto.request;

import com.example.approval.model.enums.RequestStatus;
import java.time.Instant;

public record RequestResponseDto(
        String id,
        String applicantId,
        String applicantName,
        String certificationName,
        String issuingOrganization,
        String credentialId,
        String issueDate,
        String expiryDate,
        String description,
        RequestStatus status,
        Instant submittedAt,
        String verifiedById,
        String verifiedByName,
        String remarks,
        Instant decidedAt) {
}
