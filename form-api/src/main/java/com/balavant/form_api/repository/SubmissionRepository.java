package com.balavant.form_api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.balavant.form_api.entity.Submission;

import java.util.List;
import java.util.Optional;

@Repository
public interface SubmissionRepository extends JpaRepository<Submission, String> {
    
    Optional<Submission> findById(String id);
    
    List<Submission> findByBrokerEmail(String brokerEmail);
    
    List<Submission> findByProductId(String productId);
    
    List<Submission> findByStatus(Submission.SubmissionStatus status);
    
    Optional<Submission> findByReferenceNumber(String referenceNumber);
}
