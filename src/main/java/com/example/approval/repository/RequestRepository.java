package com.example.approval.repository;

import com.example.approval.model.CertificationRequest;
import com.example.approval.model.enums.RequestStatus;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface RequestRepository extends MongoRepository<CertificationRequest, String> {
    List<CertificationRequest> findByApplicantIdOrderBySubmittedAtDesc(String applicantId);

    List<CertificationRequest> findAllByOrderBySubmittedAtDesc();

    List<CertificationRequest> findByStatusOrderBySubmittedAtDesc(RequestStatus status);
}
