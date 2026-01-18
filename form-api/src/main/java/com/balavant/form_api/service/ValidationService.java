package com.balavant.form_api.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;

import com.balavant.form_api.dto.FieldError;
import com.balavant.form_api.dto.ValidationResult;
import com.balavant.form_api.entity.Submission;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class ValidationService {
    
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@(.+)$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^[+]?[0-9\\s\\-()]+$");
    
    public ValidationResult validateStep(String productId, Integer stepNumber, Map<String, Object> data) {
        log.info("Validating step {} for product: {}", stepNumber, productId);
        
        List<FieldError> errors = new ArrayList<>();
        
        switch (stepNumber) {
            case 1 -> validatePolicyInformation(data, errors);
            case 2 -> validateInsuredDetails(data, errors, productId);
            case 3 -> validateCoverageDetails(data, errors, productId);
            case 4 -> validateRiskInformation(data, errors, productId);
            case 5 -> validateExposureData(data, errors, productId);
            case 6 -> validateDocuments(data, errors);
        }
        
        boolean isValid = errors.isEmpty();
        String message = isValid ? "Validation passed" : "Validation failed with " + errors.size() + " error(s)";
        
        return ValidationResult.builder()
            .valid(isValid)
            .errors(errors)
            .message(message)
            .build();
    }
    
    public ValidationResult validateAllSteps(Submission submission) {
        log.info("Validating all steps for submission: {}", submission.getId());
        
        List<FieldError> errors = new ArrayList<>();
        
        // Check all steps are complete
        Map<Integer, String> stepStatus = submission.getStepStatus();
        for (int i = 1; i <= 6; i++) {
            String status = stepStatus.get(i);
            if (!"COMPLETE".equals(status)) {
                errors.add(FieldError.builder()
                    .field("step" + i)
                    .message("Step " + i + " is not complete")
                    .code("STEP_INCOMPLETE")
                    .build());
            }
        }
        
        // Validate required fields based on product
        validateRequiredFields(submission, errors);
        
        boolean isValid = errors.isEmpty();
        String message = isValid ? "All validations passed" : "Validation failed with " + errors.size() + " error(s)";
        
        return ValidationResult.builder()
            .valid(isValid)
            .errors(errors)
            .message(message)
            .build();
    }
    
    private void validatePolicyInformation(Map<String, Object> data, List<FieldError> errors) {
        validateRequired(data, "policyNumber", errors);
        validateRequired(data, "effectiveDate", errors);
        validateRequired(data, "expirationDate", errors);
        
        // Cross-field validation: effectiveDate < expirationDate
        if (data.containsKey("effectiveDate") && data.containsKey("expirationDate")) {
            LocalDate effective = (LocalDate) data.get("effectiveDate");
            LocalDate expiration = (LocalDate) data.get("expirationDate");
            
            if (effective != null && expiration != null && !effective.isBefore(expiration)) {
                errors.add(FieldError.builder()
                    .field("expirationDate")
                    .message("Expiration date must be after effective date")
                    .code("INVALID_DATE_RANGE")
                    .build());
            }
        }
    }
    
    private void validateInsuredDetails(Map<String, Object> data, List<FieldError> errors, String productId) {
        validateRequired(data, "insuredName", errors);
        validateRequired(data, "address", errors);
        validateRequired(data, "city", errors);
        validateRequired(data, "state", errors);
        validateRequired(data, "zip", errors);
        validateRequired(data, "contactPerson", errors);
        validateRequired(data, "phone", errors);
        validateRequired(data, "email", errors);
        
        // Email validation
        if (data.containsKey("email") && data.get("email") != null) {
            String email = (String) data.get("email");
            if (!EMAIL_PATTERN.matcher(email).matches()) {
                errors.add(FieldError.builder()
                    .field("email")
                    .message("Invalid email format")
                    .code("INVALID_EMAIL")
                    .build());
            }
        }
        
        // Phone validation
        if (data.containsKey("phone") && data.get("phone") != null) {
            String phone = (String) data.get("phone");
            if (!PHONE_PATTERN.matcher(phone).matches()) {
                errors.add(FieldError.builder()
                    .field("phone")
                    .message("Invalid phone format")
                    .code("INVALID_PHONE")
                    .build());
            }
        }
        
        // Product-specific: DOT/MC number for Timby products
        if (productId != null && productId.startsWith("timby-")) {
            validateRequired(data, "dotMcNumber", errors);
        }
        
        // Product-specific: Business Description for De Novo
        if (productId != null && productId.startsWith("denovo-")) {
            validateRequired(data, "businessDescription", errors);
        }
    }
    
    private void validateCoverageDetails(Map<String, Object> data, List<FieldError> errors, String productId) {
        validateRequired(data, "coverageTypes", errors);
        validateRequired(data, "deductible", errors);
        
        // Product-specific validations
        if (productId != null) {
            switch (productId) {
                case "timby-mtc-monoline" -> {
                    validateRequired(data, "limitPerVehicle", errors);
                    validateRequired(data, "limitPerOccurrence", errors);
                }
                case "timby-mtc-combo" -> {
                    validateRequired(data, "limitPerVehicle", errors);
                    validateRequired(data, "apdPhysicalDamageLimit", errors);
                }
                case "timby-contractors-equipment" -> {
                    validateRequired(data, "limitPerItem", errors);
                }
                case "denovo-gl-product-recall" -> {
                    validateRequired(data, "limitPerOccurrence", errors);
                }
            }
        }
    }
    
    private void validateRiskInformation(Map<String, Object> data, List<FieldError> errors, String productId) {
        // Product-specific validations
        if (productId != null) {
            switch (productId) {
                case "timby-mtc-monoline" -> {
                    validateRequired(data, "radiusOfOperation", errors);
                    validateRequired(data, "commoditiesHauled", errors);
                    validateRequired(data, "securityMeasures", errors);
                    
                    // Validate radius is positive
                    if (data.containsKey("radiusOfOperation") && data.get("radiusOfOperation") != null) {
                        Integer radius = (Integer) data.get("radiusOfOperation");
                        if (radius < 0) {
                            errors.add(FieldError.builder()
                                .field("radiusOfOperation")
                                .message("Radius must be a positive number")
                                .code("INVALID_VALUE")
                                .build());
                        }
                    }
                }
                case "timby-mtc-combo" -> {
                    validateRequired(data, "garagingState", errors);
                    validateRequired(data, "primaryGaragingZip", errors);
                    validateRequired(data, "maintenanceProgramDocumented", errors);
                }
                case "timby-contractors-equipment" -> {
                    validateRequired(data, "storageLocationSecurity", errors);
                    validateRequired(data, "territoryOfUse", errors);
                }
                case "denovo-gl-product-recall" -> {
                    validateRequired(data, "formalRecallPlan", errors);
                    validateRequired(data, "qualityCertifications", errors);
                }
            }
        }
    }
    
    private void validateExposureData(Map<String, Object> data, List<FieldError> errors, String productId) {
        // Product-specific validations
        if (productId != null) {
            switch (productId) {
                case "timby-mtc-monoline", "timby-mtc-combo" -> {
                    validateRequired(data, "vehicleSchedule", errors);
                }
                case "timby-contractors-equipment" -> {
                    validateRequired(data, "equipmentSchedule", errors);
                }
                case "denovo-gl-product-recall" -> {
                    validateRequired(data, "annualSalesRevenue", errors);
                    validateRequired(data, "productTypes", errors);
                    validateRequired(data, "distributionChannels", errors);
                    
                    // Validate revenue is positive
                    if (data.containsKey("annualSalesRevenue") && data.get("annualSalesRevenue") != null) {
                        Double revenue = (Double) data.get("annualSalesRevenue");
                        if (revenue < 0) {
                            errors.add(FieldError.builder()
                                .field("annualSalesRevenue")
                                .message("Annual sales/revenue must be a positive number")
                                .code("INVALID_VALUE")
                                .build());
                        }
                    }
                }
            }
        }
    }
    
    private void validateDocuments(Map<String, Object> data, List<FieldError> errors) {
        // Document validation is typically handled separately via file upload endpoints
        log.info("Document validation - handled via upload endpoints");
    }
    
    private void validateRequiredFields(Submission submission, List<FieldError> errors) {
        // Basic required fields for all products
        if (submission.getPolicyNumber() == null || submission.getPolicyNumber().isBlank()) {
            errors.add(createFieldError("policyNumber", "Policy number is required"));
        }
        if (submission.getEffectiveDate() == null) {
            errors.add(createFieldError("effectiveDate", "Effective date is required"));
        }
        if (submission.getExpirationDate() == null) {
            errors.add(createFieldError("expirationDate", "Expiration date is required"));
        }
        if (submission.getInsuredName() == null || submission.getInsuredName().isBlank()) {
            errors.add(createFieldError("insuredName", "Insured name is required"));
        }
        if (submission.getCoverageTypes() == null || submission.getCoverageTypes().isEmpty()) {
            errors.add(createFieldError("coverageTypes", "Coverage types are required"));
        }
        if (submission.getDeductible() == null || submission.getDeductible().isBlank()) {
            errors.add(createFieldError("deductible", "Deductible is required"));
        }
    }
    
    private void validateRequired(Map<String, Object> data, String field, List<FieldError> errors) {
        if (!data.containsKey(field) || data.get(field) == null || 
            (data.get(field) instanceof String && ((String) data.get(field)).isBlank())) {
            errors.add(FieldError.builder()
                .field(field)
                .message(formatFieldName(field) + " is required")
                .code("REQUIRED")
                .build());
        }
    }
    
    private FieldError createFieldError(String field, String message) {
        return FieldError.builder()
            .field(field)
            .message(message)
            .code("REQUIRED")
            .build();
    }
    
    private String formatFieldName(String field) {
        // Convert camelCase to Title Case
        return field.replaceAll("([A-Z])", " $1")
            .replaceAll("^.", String.valueOf(Character.toUpperCase(field.charAt(0))));
    }
}
