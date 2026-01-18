package com.balavant.form_api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.balavant.form_api.entity.Document;

import java.util.List;

@Repository
public interface DocumentRepository extends JpaRepository<Document, String> {
    
    List<Document> findBySubmissionId(String submissionId);
    
    List<Document> findBySubmissionIdAndDocumentType(String submissionId, String documentType);
}
