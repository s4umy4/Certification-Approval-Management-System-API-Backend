package com.example.approval.service;

import com.example.approval.dto.request.CreateRequestDto;
import com.example.approval.exception.BadRequestException;
import com.example.approval.exception.ConflictException;
import com.example.approval.exception.ForbiddenException;
import com.example.approval.exception.ResourceNotFoundException;
import com.example.approval.model.CertificationRequest;
import com.example.approval.model.enums.RequestStatus;
import com.example.approval.model.enums.Role;
import com.example.approval.repository.RequestRepository;
import com.example.approval.security.UserPrincipal;
import java.time.Instant;
import java.util.List;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

@Service
public class RequestService {

    private final RequestRepository requests;
    private final MongoTemplate mongoTemplate;

    public RequestService(RequestRepository requests, MongoTemplate mongoTemplate) {
        this.requests = requests;
        this.mongoTemplate = mongoTemplate;
    }

    // ------------------------------------------------------------------ APPLICANT

    public CertificationRequest submit(CreateRequestDto dto, UserPrincipal applicant) {
        if (dto.expiryDate() != null && dto.expiryDate().isBefore(dto.issueDate())) {
            throw new BadRequestException("expiryDate cannot be before issueDate");
        }
        CertificationRequest r = new CertificationRequest();
        r.setApplicantId(applicant.getId());
        r.setApplicantName(applicant.getUser().getName());
        r.setCertificationName(dto.certificationName().trim());
        r.setIssuingOrganization(dto.issuingOrganization().trim());
        r.setCredentialId(dto.credentialId());
        r.setIssueDate(dto.issueDate().toString());
        r.setExpiryDate(dto.expiryDate() == null ? null : dto.expiryDate().toString());
        r.setDescription(dto.description());
        r.setStatus(RequestStatus.PENDING);      // every new request starts as PENDING
        r.setSubmittedAt(Instant.now());
        return requests.save(r);
    }

    public List<CertificationRequest> myRequests(UserPrincipal applicant) {
        return requests.findByApplicantIdOrderBySubmittedAtDesc(applicant.getId());
    }

    // ------------------------------------------------------------------ VERIFIER

    public List<CertificationRequest> all(RequestStatus status) {
        return status == null
                ? requests.findAllByOrderBySubmittedAtDesc()
                : requests.findByStatusOrderBySubmittedAtDesc(status);
    }

    public CertificationRequest verify(String id, String remarks, UserPrincipal verifier) {
        return decide(id, RequestStatus.VERIFIED, remarks, verifier);
    }

    public CertificationRequest reject(String id, String remarks, UserPrincipal verifier) {
        if (remarks == null || remarks.isBlank()) {
            throw new BadRequestException("Remarks are required when rejecting a request");
        }
        return decide(id, RequestStatus.REJECTED, remarks, verifier);
    }

    // ------------------------------------------------------------------ BOTH ROLES

    /** Status is always read live from MongoDB. An APPLICANT may only read their own request. */
    public CertificationRequest getById(String id, UserPrincipal caller) {
        CertificationRequest r = requests.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Certification request not found"));
        boolean isApplicant = caller.getUser().getRole() == Role.APPLICANT;
        if (isApplicant && !r.getApplicantId().equals(caller.getId())) {
            throw new ForbiddenException("You can only view your own certification requests");
        }
        return r;
    }

    // ------------------------------------------------------------------ CRITICAL BUSINESS RULE

    /**
     * Verify-once rule. A single atomic MongoDB findAndModify updates the document ONLY IF its status is
     * still PENDING. Two verifiers clicking at the same moment cannot both succeed: MongoDB lets exactly
     * one update match; the other gets null and a 409 Conflict. A VERIFIED or REJECTED request can never
     * be changed again.
     */
    private CertificationRequest decide(String id, RequestStatus outcome, String remarks, UserPrincipal verifier) {
        Query onlyIfPending = new Query(Criteria.where("id").is(id).and("status").is(RequestStatus.PENDING));
        Update update = new Update()
                .set("status", outcome)
                .set("verifiedById", verifier.getId())
                .set("verifiedByName", verifier.getUser().getName())
                .set("remarks", remarks == null ? null : remarks.trim())
                .set("decidedAt", Instant.now());

        CertificationRequest updated = mongoTemplate.findAndModify(
                onlyIfPending, update, FindAndModifyOptions.options().returnNew(true), CertificationRequest.class);

        if (updated == null) {
            if (!requests.existsById(id)) {
                throw new ResourceNotFoundException("Certification request not found");
            }
            throw new ConflictException(
                    "This certification request has already been verified or rejected. No further action is allowed.");
        }
        return updated;
    }
}
