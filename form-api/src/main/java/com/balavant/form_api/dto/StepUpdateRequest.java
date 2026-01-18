package com.balavant.form_api.dto;

import java.util.Map;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Step update request")
public class StepUpdateRequest {
    
    @Schema(description = "Step number (1-6)", example = "1")
    private Integer stepNumber;
    
    @Schema(description = "Step data as key-value pairs")
    private Map<String, Object> data;
}
