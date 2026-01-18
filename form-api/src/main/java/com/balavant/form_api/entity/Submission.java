package com.balavant.form_api.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Entity
@Table(name = "submissions")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Submission {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    
    @Column(nullable = false)
    private String productId;
    
    @Column(nullable = false)
    private String brokerEmail;
    
    private String brokerName;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private SubmissionStatus status = SubmissionStatus.DRAFT;
    
    // Step 1: Policy Information
    private String policyNumber;
    private LocalDate effectiveDate;
    private LocalDate expirationDate;
    
    // Step 2: Insured Details
    private String insuredName;
    private String businessDescription;
    private String address;
    private String city;
    private String state;
    private String zip;
    private String dotMcNumber;
    private String contactPerson;
    private String phone;
    private String email;
    
    // Step 3: Coverage Details
    @ElementCollection
    @CollectionTable(name = "coverage_types", joinColumns = @JoinColumn(name = "submission_id"))
    @Column(name = "coverage_type")
    @Builder.Default
    private List<String> coverageTypes = new ArrayList<>();
    
    private String limitPerVehicle;
    private String limitPerOccurrence;
    private String apdPhysicalDamageLimit;
    private String limitPerItem;
    private String deductible;
    
    // Step 4: Risk Information
    private Integer radiusOfOperation;
    
    @Column(length = 1000)
    private String commoditiesHauled;
    
    @Column(length = 1000)
    private String securityMeasures;
    
    private String garagingState;
    private String primaryGaragingZip;
    private String maintenanceProgramDocumented;
    
    @Column(length = 1000)
    private String storageLocationSecurity;
    
    private String territoryOfUse;
    private String formalRecallPlan;
    
    @Column(length = 1000)
    private String qualityCertifications;
    
    // Step 5: Exposure Data
    @Column(length = 2000)
    private String vehicleSchedule;
    
    @Column(length = 2000)
    private String equipmentSchedule;
    
    private Double annualSalesRevenue;
    
    @Column(length = 1000)
    private String productTypes;
    
    @Column(length = 1000)
    private String distributionChannels;
    
    // Step Status Tracking
    @ElementCollection
    @CollectionTable(name = "step_status", joinColumns = @JoinColumn(name = "submission_id"))
    @MapKeyColumn(name = "step_number")
    @Column(name = "status")
    @Builder.Default
    private Map<Integer, String> stepStatus = new HashMap<>();
    
    // Timestamps
    @Column(nullable = false, updatable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
    
    @Column(nullable = false)
    @Builder.Default
    private LocalDateTime updatedAt = LocalDateTime.now();
    
    private LocalDateTime submittedAt;
    
    private String referenceNumber;
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    public enum SubmissionStatus {
        DRAFT,
        SUBMITTED,
        UNDER_REVIEW,
        APPROVED,
        REJECTED
    }
}
