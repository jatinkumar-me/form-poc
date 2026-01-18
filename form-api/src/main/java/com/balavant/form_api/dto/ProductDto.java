package com.balavant.form_api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Product information")
public class ProductDto {
    
    @Schema(description = "Product identifier", example = "timby-mtc-monoline")
    private String id;
    
    @Schema(description = "Product display name", example = "Timby — MTC Monoline (Admitted)")
    private String name;
    
    @Schema(description = "Product category", example = "TIMBY_INLAND_MARINE")
    private String category;
    
    @Schema(description = "Product description")
    private String description;
}
