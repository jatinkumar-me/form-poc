package com.balavant.form_api.dto;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Validation result for a step")
public class ValidationResult {
    
    @Schema(description = "Whether validation passed")
    private boolean valid;
    
    @Schema(description = "List of validation errors")
    private List<FieldError> errors;
    
    @Schema(description = "Validation message")
    private String message;
}
