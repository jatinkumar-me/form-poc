package com.balavant.form_api.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "documents")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Document {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false)
    private String submissionId;

    @Column(nullable = false)
    private String documentType;

    @Column(nullable = false)
    private String fileName;

    private Long fileSize;

    private String contentType;

    @Column(nullable = false)
    private String storageKey;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private DocumentStatus status = DocumentStatus.UPLOADED;

    @Column(nullable = false, updatable = false)
    @Builder.Default
    private LocalDateTime uploadedAt = LocalDateTime.now();

    public enum DocumentStatus {
        UPLOADED,
        MISSING,
        REJECTED,
        APPROVED
    }
}
