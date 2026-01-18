package com.balavant.form_api.dto;

import java.time.LocalDateTime;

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
@Schema(description = "Submission confirmation after final submit")
public class SubmissionConfirmation {
    
    @Schema(description = "Submission identifier")
    private String submissionId;
    
    @Schema(description = "Unique reference number", example = "REF-ABC12345")
    private String referenceNumber;
    
    @Schema(description = "Submission status", example = "SUBMITTED")
    private String status;
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Schema(description = "Submission timestamp")
    private LocalDateTime submittedAt;
    
    @Schema(description = "Confirmation message")
    private String message;
}
