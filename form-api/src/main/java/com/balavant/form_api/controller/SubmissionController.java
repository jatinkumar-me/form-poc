package com.balavant.form_api.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.balavant.form_api.dto.StepUpdateRequest;
import com.balavant.form_api.dto.SubmissionConfirmation;
import com.balavant.form_api.dto.SubmissionCreateRequest;
import com.balavant.form_api.dto.SubmissionRequest;
import com.balavant.form_api.dto.SubmissionResponse;
import com.balavant.form_api.dto.ValidationResult;
import com.balavant.form_api.service.SubmissionService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/submissions")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "Submissions", description = "Intake submission operations")
public class SubmissionController {
    
    private final SubmissionService submissionService;
    
    @PostMapping
    @Operation(
        summary = "Create new submission",
        description = "Initialize a new intake submission for a specific product"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "201",
            description = "Submission created successfully",
            content = @Content(schema = @Schema(implementation = SubmissionResponse.class))
        ),
        @ApiResponse(responseCode = "400", description = "Invalid request")
    })
    public ResponseEntity<SubmissionResponse> createSubmission(
            @Valid @RequestBody SubmissionCreateRequest request) {
        SubmissionResponse response = submissionService.createSubmission(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @GetMapping
    @Operation(
        summary = "Get all submissions",
        description = "Retrieve all submissions in the system"
    )
    @ApiResponse(
        responseCode = "200",
        description = "List of submissions retrieved successfully"
    )
    public ResponseEntity<List<SubmissionResponse>> getAllSubmissions() {
        List<SubmissionResponse> submissions = submissionService.getAllSubmissions();
        return ResponseEntity.ok(submissions);
    }
    
    @GetMapping("/{id}")
    @Operation(
        summary = "Get submission by ID",
        description = "Retrieve a specific submission with all captured data"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Submission retrieved successfully",
            content = @Content(schema = @Schema(implementation = SubmissionResponse.class))
        ),
        @ApiResponse(responseCode = "404", description = "Submission not found")
    })
    public ResponseEntity<SubmissionResponse> getSubmission(
            @Parameter(description = "Submission ID", example = "123e4567-e89b-12d3-a456-426614174000")
            @PathVariable String id) {
        SubmissionResponse response = submissionService.getSubmissionById(id);
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{id}/step")
    @Operation(
        summary = "Update submission step",
        description = "Update data for a specific step in the submission"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Step updated successfully",
            content = @Content(schema = @Schema(implementation = SubmissionResponse.class))
        ),
        @ApiResponse(responseCode = "400", description = "Validation error"),
        @ApiResponse(responseCode = "404", description = "Submission not found")
    })
    public ResponseEntity<SubmissionResponse> updateStep(
            @Parameter(description = "Submission ID")
            @PathVariable String id,
            @Valid @RequestBody StepUpdateRequest request) {
        SubmissionResponse response = submissionService.updateStep(id, request);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/{id}/validate-step")
    @Operation(
        summary = "Validate submission step",
        description = "Validates data for a specific step without saving"
    )
    @ApiResponse(
        responseCode = "200",
        description = "Validation result",
        content = @Content(schema = @Schema(implementation = ValidationResult.class))
    )
    public ResponseEntity<ValidationResult> validateStep(
            @Parameter(description = "Submission ID")
            @PathVariable String id,
            @Parameter(description = "Step number (1-6)", example = "1")
            @RequestParam Integer stepNumber,
            @RequestBody Map<String, Object> data) {
        ValidationResult result = submissionService.validateStep(id, stepNumber, data);
        return ResponseEntity.ok(result);
    }
    
    @PutMapping("/{id}/complete")
    @Operation(
        summary = "Submit complete form",
        description = "Submit all form data at once (alternative to step-by-step)"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Form submitted successfully",
            content = @Content(schema = @Schema(implementation = SubmissionResponse.class))
        ),
        @ApiResponse(responseCode = "400", description = "Validation error")
    })
    public ResponseEntity<SubmissionResponse> submitCompleteForm(
            @Parameter(description = "Submission ID")
            @PathVariable String id,
            @Valid @RequestBody SubmissionRequest request) {
        SubmissionResponse response = submissionService.submitCompleteForm(id, request);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/{id}/submit")
    @Operation(
        summary = "Final submission",
        description = "Submit the intake for underwriting review after all steps are complete"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Submission accepted for review",
            content = @Content(schema = @Schema(implementation = SubmissionConfirmation.class))
        ),
        @ApiResponse(responseCode = "400", description = "Incomplete submission")
    })
    public ResponseEntity<SubmissionConfirmation> finalSubmit(
            @Parameter(description = "Submission ID")
            @PathVariable String id) {
        SubmissionConfirmation confirmation = submissionService.finalSubmit(id);
        return ResponseEntity.ok(confirmation);
    }
}
