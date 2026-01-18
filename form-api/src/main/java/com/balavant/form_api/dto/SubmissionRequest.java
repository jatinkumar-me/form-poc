package com.balavant.form_api.dto;

import java.time.LocalDate;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Complete submission data from all steps")
public class SubmissionRequest {
    
    @Schema(description = "Product identifier")
    private String productId;
    
    // Step 1: Policy Information
    @Schema(description = "Policy number")
    private String policyNumber;
    
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "Policy effective date", example = "2025-01-01")
    private LocalDate effectiveDate;
    
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "Policy expiration date", example = "2026-01-01")
    private LocalDate expirationDate;
    
    // Step 2: Insured Details
    @Schema(description = "Insured company/person name")
    private String insuredName;
    
    @Schema(description = "Business description")
    private String businessDescription;
    
    @Schema(description = "Street address")
    private String address;
    
    @Schema(description = "City")
    private String city;
    
    @Schema(description = "State code", example = "CA")
    private String state;
    
    @Schema(description = "ZIP code", example = "90210")
    private String zip;
    
    @Schema(description = "DOT/MC Number for trucking companies")
    private String dotMcNumber;
    
    @Schema(description = "Contact person name")
    private String contactPerson;
    
    @Schema(description = "Contact phone", example = "+1-555-1234")
    private String phone;
    
    @Email
    @Schema(description = "Contact email", example = "contact@company.com")
    private String email;
    
    // Step 3: Coverage Details
    @Schema(description = "List of coverage types")
    private List<String> coverageTypes;
    
    @Schema(description = "Limit per vehicle", example = "$1,000,000")
    private String limitPerVehicle;
    
    @Schema(description = "Limit per occurrence", example = "$2,000,000")
    private String limitPerOccurrence;
    
    @Schema(description = "APD physical damage limit", example = "$500,000")
    private String apdPhysicalDamageLimit;
    
    @Schema(description = "Limit per item", example = "$100,000")
    private String limitPerItem;
    
    @Schema(description = "Deductible amount", example = "$5,000")
    private String deductible;
    
    // Step 4: Risk Information
    @Schema(description = "Radius of operation in miles", example = "500")
    private Integer radiusOfOperation;
    
    @Schema(description = "Types of commodities hauled")
    private String commoditiesHauled;
    
    @Schema(description = "Security measures in place")
    private String securityMeasures;
    
    @Schema(description = "Primary garaging state", example = "TX")
    private String garagingState;
    
    @Schema(description = "Primary garaging ZIP code")
    private String primaryGaragingZip;
    
    @Schema(description = "Maintenance program documented", example = "Yes")
    private String maintenanceProgramDocumented;
    
    @Schema(description = "Storage location security details")
    private String storageLocationSecurity;
    
    @Schema(description = "Territory of use", example = "Regional")
    private String territoryOfUse;
    
    @Schema(description = "Formal recall plan in place", example = "Yes")
    private String formalRecallPlan;
    
    @Schema(description = "Quality certifications held")
    private String qualityCertifications;
    
    // Step 5: Exposure Data
    @Schema(description = "Vehicle schedule details or CSV reference")
    private String vehicleSchedule;
    
    @Schema(description = "Equipment schedule details or CSV reference")
    private String equipmentSchedule;
    
    @Schema(description = "Annual sales/revenue", example = "5000000.00")
    private Double annualSalesRevenue;
    
    @Schema(description = "Types of products manufactured/sold")
    private String productTypes;
    
    @Schema(description = "Distribution channels used")
    private String distributionChannels;
}
