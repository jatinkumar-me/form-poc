package com.balavant.form_api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Field-level validation error")
public class FieldError {
    
    @Schema(description = "Field name", example = "policyNumber")
    private String field;
    
    @Schema(description = "Error message", example = "Policy number is required")
    private String message;
    
    @Schema(description = "Error code", example = "REQUIRED")
    private String code;
}
