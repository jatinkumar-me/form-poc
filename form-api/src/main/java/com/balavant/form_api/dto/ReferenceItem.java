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
@Schema(description = "Reference data item")
public class ReferenceItem {
    
    @Schema(description = "Item code", example = "CA")
    private String code;
    
    @Schema(description = "Display label", example = "California")
    private String label;
    
    @Schema(description = "Value", example = "CA")
    private String value;
}
