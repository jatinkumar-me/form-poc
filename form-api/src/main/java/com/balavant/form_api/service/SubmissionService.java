package com.balavant.form_api.service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.balavant.form_api.dto.StepUpdateRequest;
import com.balavant.form_api.dto.SubmissionConfirmation;
import com.balavant.form_api.dto.SubmissionCreateRequest;
import com.balavant.form_api.dto.SubmissionRequest;
import com.balavant.form_api.dto.SubmissionResponse;
import com.balavant.form_api.dto.ValidationResult;
import com.balavant.form_api.entity.Submission;
import com.balavant.form_api.repository.SubmissionRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class SubmissionService {
    
    private final SubmissionRepository submissionRepository;
    private final ValidationService validationService;
    
    public SubmissionResponse createSubmission(SubmissionCreateRequest request) {
        log.info("Creating new submission for product: {}", request.getProductId());
        
        Submission submission = Submission.builder()
            .productId(request.getProductId())
            .brokerEmail(request.getBrokerEmail())
            .brokerName(request.getBrokerName())
            .status(Submission.SubmissionStatus.DRAFT)
            .build();
        
        // Initialize step status
        Map<Integer, String> stepStatus = new HashMap<>();
        for (int i = 1; i <= 6; i++) {
            stepStatus.put(i, "NOT_STARTED");
        }
        submission.setStepStatus(stepStatus);
        
        Submission saved = submissionRepository.save(submission);
        log.info("Submission created with ID: {}", saved.getId());
        
        return mapToResponse(saved);
    }
    
    public SubmissionResponse getSubmissionById(String id) {
        log.info("Fetching submission: {}", id);
        
        Submission submission = submissionRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Submission not found: " + id));
        
        return mapToResponse(submission);
    }
    
    public List<SubmissionResponse> getAllSubmissions() {
        log.info("Fetching all submissions");
        
        return submissionRepository.findAll().stream()
            .map(this::mapToResponse)
            .toList();
    }
    
    public SubmissionResponse updateStep(String id, StepUpdateRequest request) {
        log.info("Updating submission {} - Step {}", id, request.getStepNumber());
        
        Submission submission = submissionRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Submission not found: " + id));
        
        // Validate step data
        ValidationResult validation = validationService.validateStep(
            submission.getProductId(), 
            request.getStepNumber(), 
            request.getData()
        );
        
        if (!validation.isValid()) {
            throw new RuntimeException("Validation failed: " + validation.getMessage());
        }
        
        // Update submission based on step
        updateSubmissionData(submission, request.getStepNumber(), request.getData());
        
        // Update step status
        submission.getStepStatus().put(request.getStepNumber(), "COMPLETE");
        submission.setUpdatedAt(LocalDateTime.now());
        
        Submission updated = submissionRepository.save(submission);
        log.info("Step {} completed for submission {}", request.getStepNumber(), id);
        
        return mapToResponse(updated);
    }
    
    public SubmissionResponse submitCompleteForm(String id, SubmissionRequest request) {
        log.info("Submitting complete form for submission: {}", id);
        
        Submission submission = submissionRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Submission not found: " + id));
        
        // Update all fields
        updateAllFields(submission, request);
        
        // Mark all steps as complete
        for (int i = 1; i <= 6; i++) {
            submission.getStepStatus().put(i, "COMPLETE");
        }
        
        submission.setUpdatedAt(LocalDateTime.now());
        
        Submission updated = submissionRepository.save(submission);
        log.info("Complete form submitted for: {}", id);
        
        return mapToResponse(updated);
    }
    
    public ValidationResult validateStep(String id, Integer stepNumber, Map<String, Object> data) {
        log.info("Validating submission {} - Step {}", id, stepNumber);
        
        Submission submission = submissionRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Submission not found: " + id));
        
        return validationService.validateStep(submission.getProductId(), stepNumber, data);
    }
    
    public SubmissionConfirmation finalSubmit(String id) {
        log.info("Final submission for: {}", id);
        
        Submission submission = submissionRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Submission not found: " + id));
        
        // Validate all steps are complete
        ValidationResult validation = validationService.validateAllSteps(submission);
        if (!validation.isValid()) {
            throw new RuntimeException("Cannot submit: " + validation.getMessage());
        }
        
        // Generate reference number
        String referenceNumber = "REF-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        
        submission.setStatus(Submission.SubmissionStatus.SUBMITTED);
        submission.setSubmittedAt(LocalDateTime.now());
        submission.setReferenceNumber(referenceNumber);
        
        submissionRepository.save(submission);
        
        log.info("Submission {} finalized with reference: {}", id, referenceNumber);
        
        return SubmissionConfirmation.builder()
            .submissionId(id)
            .referenceNumber(referenceNumber)
            .status("SUBMITTED")
            .submittedAt(LocalDateTime.now())
            .message("Your submission has been received successfully and is now under review.")
            .build();
    }
    
    private void updateSubmissionData(Submission submission, Integer step, Map<String, Object> data) {
        switch (step) {
            case 1 -> updatePolicyInformation(submission, data);
            case 2 -> updateInsuredDetails(submission, data);
            case 3 -> updateCoverageDetails(submission, data);
            case 4 -> updateRiskInformation(submission, data);
            case 5 -> updateExposureData(submission, data);
            case 6 -> log.info("Step 6 (documents) handled separately");
        }
    }
    
    private void updatePolicyInformation(Submission submission, Map<String, Object> data) {
        if (data.containsKey("policyNumber")) {
            submission.setPolicyNumber((String) data.get("policyNumber"));
        }
        if (data.containsKey("effectiveDate")) {
            submission.setEffectiveDate((java.time.LocalDate) data.get("effectiveDate"));
        }
        if (data.containsKey("expirationDate")) {
            submission.setExpirationDate((java.time.LocalDate) data.get("expirationDate"));
        }
    }
    
    private void updateInsuredDetails(Submission submission, Map<String, Object> data) {
        data.forEach((key, value) -> {
            switch (key) {
                case "insuredName" -> submission.setInsuredName((String) value);
                case "businessDescription" -> submission.setBusinessDescription((String) value);
                case "address" -> submission.setAddress((String) value);
                case "city" -> submission.setCity((String) value);
                case "state" -> submission.setState((String) value);
                case "zip" -> submission.setZip((String) value);
                case "dotMcNumber" -> submission.setDotMcNumber((String) value);
                case "contactPerson" -> submission.setContactPerson((String) value);
                case "phone" -> submission.setPhone((String) value);
                case "email" -> submission.setEmail((String) value);
            }
        });
    }
    
    private void updateCoverageDetails(Submission submission, Map<String, Object> data) {
        if (data.containsKey("coverageTypes")) {
            submission.setCoverageTypes((List<String>) data.get("coverageTypes"));
        }
        if (data.containsKey("limitPerVehicle")) {
            submission.setLimitPerVehicle((String) data.get("limitPerVehicle"));
        }
        if (data.containsKey("limitPerOccurrence")) {
            submission.setLimitPerOccurrence((String) data.get("limitPerOccurrence"));
        }
        if (data.containsKey("apdPhysicalDamageLimit")) {
            submission.setApdPhysicalDamageLimit((String) data.get("apdPhysicalDamageLimit"));
        }
        if (data.containsKey("limitPerItem")) {
            submission.setLimitPerItem((String) data.get("limitPerItem"));
        }
        if (data.containsKey("deductible")) {
            submission.setDeductible((String) data.get("deductible"));
        }
    }
    
    private void updateRiskInformation(Submission submission, Map<String, Object> data) {
        data.forEach((key, value) -> {
            switch (key) {
                case "radiusOfOperation" -> submission.setRadiusOfOperation((Integer) value);
                case "commoditiesHauled" -> submission.setCommoditiesHauled((String) value);
                case "securityMeasures" -> submission.setSecurityMeasures((String) value);
                case "garagingState" -> submission.setGaragingState((String) value);
                case "primaryGaragingZip" -> submission.setPrimaryGaragingZip((String) value);
                case "maintenanceProgramDocumented" -> submission.setMaintenanceProgramDocumented((String) value);
                case "storageLocationSecurity" -> submission.setStorageLocationSecurity((String) value);
                case "territoryOfUse" -> submission.setTerritoryOfUse((String) value);
                case "formalRecallPlan" -> submission.setFormalRecallPlan((String) value);
                case "qualityCertifications" -> submission.setQualityCertifications((String) value);
            }
        });
    }
    
    private void updateExposureData(Submission submission, Map<String, Object> data) {
        data.forEach((key, value) -> {
            switch (key) {
                case "vehicleSchedule" -> submission.setVehicleSchedule((String) value);
                case "equipmentSchedule" -> submission.setEquipmentSchedule((String) value);
                case "annualSalesRevenue" -> submission.setAnnualSalesRevenue((Double) value);
                case "productTypes" -> submission.setProductTypes((String) value);
                case "distributionChannels" -> submission.setDistributionChannels((String) value);
            }
        });
    }
    
    private void updateAllFields(Submission submission, SubmissionRequest request) {
        // Policy Information
        submission.setPolicyNumber(request.getPolicyNumber());
        submission.setEffectiveDate(request.getEffectiveDate());
        submission.setExpirationDate(request.getExpirationDate());
        
        // Insured Details
        submission.setInsuredName(request.getInsuredName());
        submission.setBusinessDescription(request.getBusinessDescription());
        submission.setAddress(request.getAddress());
        submission.setCity(request.getCity());
        submission.setState(request.getState());
        submission.setZip(request.getZip());
        submission.setDotMcNumber(request.getDotMcNumber());
        submission.setContactPerson(request.getContactPerson());
        submission.setPhone(request.getPhone());
        submission.setEmail(request.getEmail());
        
        // Coverage Details
        submission.setCoverageTypes(request.getCoverageTypes());
        submission.setLimitPerVehicle(request.getLimitPerVehicle());
        submission.setLimitPerOccurrence(request.getLimitPerOccurrence());
        submission.setApdPhysicalDamageLimit(request.getApdPhysicalDamageLimit());
        submission.setLimitPerItem(request.getLimitPerItem());
        submission.setDeductible(request.getDeductible());
        
        // Risk Information
        submission.setRadiusOfOperation(request.getRadiusOfOperation());
        submission.setCommoditiesHauled(request.getCommoditiesHauled());
        submission.setSecurityMeasures(request.getSecurityMeasures());
        submission.setGaragingState(request.getGaragingState());
        submission.setPrimaryGaragingZip(request.getPrimaryGaragingZip());
        submission.setMaintenanceProgramDocumented(request.getMaintenanceProgramDocumented());
        submission.setStorageLocationSecurity(request.getStorageLocationSecurity());
        submission.setTerritoryOfUse(request.getTerritoryOfUse());
        submission.setFormalRecallPlan(request.getFormalRecallPlan());
        submission.setQualityCertifications(request.getQualityCertifications());
        
        // Exposure Data
        submission.setVehicleSchedule(request.getVehicleSchedule());
        submission.setEquipmentSchedule(request.getEquipmentSchedule());
        submission.setAnnualSalesRevenue(request.getAnnualSalesRevenue());
        submission.setProductTypes(request.getProductTypes());
        submission.setDistributionChannels(request.getDistributionChannels());
    }
    
    private SubmissionResponse mapToResponse(Submission submission) {
        return SubmissionResponse.builder()
            .id(submission.getId())
            .productId(submission.getProductId())
            .brokerEmail(submission.getBrokerEmail())
            .brokerName(submission.getBrokerName())
            .status(submission.getStatus().name())
            .policyNumber(submission.getPolicyNumber())
            .effectiveDate(submission.getEffectiveDate())
            .expirationDate(submission.getExpirationDate())
            .insuredName(submission.getInsuredName())
            .businessDescription(submission.getBusinessDescription())
            .address(submission.getAddress())
            .city(submission.getCity())
            .state(submission.getState())
            .zip(submission.getZip())
            .dotMcNumber(submission.getDotMcNumber())
            .contactPerson(submission.getContactPerson())
            .phone(submission.getPhone())
            .email(submission.getEmail())
            .coverageTypes(submission.getCoverageTypes())
            .limitPerVehicle(submission.getLimitPerVehicle())
            .limitPerOccurrence(submission.getLimitPerOccurrence())
            .apdPhysicalDamageLimit(submission.getApdPhysicalDamageLimit())
            .limitPerItem(submission.getLimitPerItem())
            .deductible(submission.getDeductible())
            .radiusOfOperation(submission.getRadiusOfOperation())
            .commoditiesHauled(submission.getCommoditiesHauled())
            .securityMeasures(submission.getSecurityMeasures())
            .garagingState(submission.getGaragingState())
            .primaryGaragingZip(submission.getPrimaryGaragingZip())
            .maintenanceProgramDocumented(submission.getMaintenanceProgramDocumented())
            .storageLocationSecurity(submission.getStorageLocationSecurity())
            .territoryOfUse(submission.getTerritoryOfUse())
            .formalRecallPlan(submission.getFormalRecallPlan())
            .qualityCertifications(submission.getQualityCertifications())
            .vehicleSchedule(submission.getVehicleSchedule())
            .equipmentSchedule(submission.getEquipmentSchedule())
            .annualSalesRevenue(submission.getAnnualSalesRevenue())
            .productTypes(submission.getProductTypes())
            .distributionChannels(submission.getDistributionChannels())
            .stepStatus(submission.getStepStatus())
            .createdAt(submission.getCreatedAt())
            .updatedAt(submission.getUpdatedAt())
            .submittedAt(submission.getSubmittedAt())
            .referenceNumber(submission.getReferenceNumber())
            .build();
    }
}
