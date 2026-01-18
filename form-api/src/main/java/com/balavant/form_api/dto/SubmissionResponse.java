package com.balavant.form_api.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonFormat;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Submission response with full details")
public class SubmissionResponse {
    
    @Schema(description = "Unique submission identifier")
    private String id;
    
    @Schema(description = "Product identifier")
    private String productId;
    
    @Schema(description = "Broker email")
    private String brokerEmail;
    
    @Schema(description = "Broker name")
    private String brokerName;
    
    @Schema(description = "Current submission status")
    private String status;
    
    // Policy Information
    private String policyNumber;
    
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate effectiveDate;
    
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate expirationDate;
    
    // Insured Details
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
    
    // Coverage Details
    private List<String> coverageTypes;
    private String limitPerVehicle;
    private String limitPerOccurrence;
    private String apdPhysicalDamageLimit;
    private String limitPerItem;
    private String deductible;
    
    // Risk Information
    private Integer radiusOfOperation;
    private String commoditiesHauled;
    private String securityMeasures;
    private String garagingState;
    private String primaryGaragingZip;
    private String maintenanceProgramDocumented;
    private String storageLocationSecurity;
    private String territoryOfUse;
    private String formalRecallPlan;
    private String qualityCertifications;
    
    // Exposure Data
    private String vehicleSchedule;
    private String equipmentSchedule;
    private Double annualSalesRevenue;
    private String productTypes;
    private String distributionChannels;
    
    // Step Status
    @Schema(description = "Status of each step")
    private Map<Integer, String> stepStatus;
    
    // Timestamps
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime createdAt;
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime updatedAt;
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime submittedAt;
    
    @Schema(description = "Reference number for submitted applications")
    private String referenceNumber;
}
