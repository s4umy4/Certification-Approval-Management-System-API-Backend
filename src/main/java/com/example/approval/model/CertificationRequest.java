package com.example.approval.model;

import com.example.approval.model.enums.RequestStatus;
import java.time.Instant;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/** Collection 2: certification_requests */
@Getter
@Setter
@Document(collection = "certification_requests")
public class CertificationRequest {

    @Id
    private String id;

    // ---- submitted by the APPLICANT ----
    @Indexed
    private String applicantId;
    private String applicantName;
    private String certificationName;
    private String issuingOrganization;
    private String credentialId;
    private String issueDate;      // ISO yyyy-MM-dd (stored as text to avoid time-zone shifts)
    private String expiryDate;     // ISO yyyy-MM-dd, optional
    private String description;

    @Indexed
    private RequestStatus status;  // PENDING -> VERIFIED or REJECTED (final)
    private Instant submittedAt;

    // ---- filled by the VERIFIER, exactly once ----
    private String verifiedById;
    private String verifiedByName;
    private String remarks;
    private Instant decidedAt;
}
