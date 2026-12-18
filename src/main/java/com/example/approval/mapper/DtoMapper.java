package com.example.approval.mapper;

import com.example.approval.dto.request.RequestResponseDto;
import com.example.approval.dto.user.UserResponseDto;
import com.example.approval.model.CertificationRequest;
import com.example.approval.model.User;

/** Model -> DTO conversion. The password hash never leaves the server. */
public final class DtoMapper {

    private DtoMapper() {
    }

    public static UserResponseDto user(User u) {
        return new UserResponseDto(u.getId(), u.getName(), u.getEmail(), u.getRole(), u.getCreatedAt());
    }

    public static RequestResponseDto request(CertificationRequest r) {
        return new RequestResponseDto(
                r.getId(), r.getApplicantId(), r.getApplicantName(),
                r.getCertificationName(), r.getIssuingOrganization(), r.getCredentialId(),
                r.getIssueDate(), r.getExpiryDate(), r.getDescription(),
                r.getStatus(), r.getSubmittedAt(),
                r.getVerifiedById(), r.getVerifiedByName(), r.getRemarks(), r.getDecidedAt());
    }
}
