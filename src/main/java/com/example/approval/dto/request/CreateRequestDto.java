package com.example.approval.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record CreateRequestDto(
        @NotBlank @Size(max = 150) String certificationName,
        @NotBlank @Size(max = 150) String issuingOrganization,
        @Size(max = 100) String credentialId,
        @NotNull @PastOrPresent LocalDate issueDate,
        LocalDate expiryDate,
        @Size(max = 1000) String description) {
}
