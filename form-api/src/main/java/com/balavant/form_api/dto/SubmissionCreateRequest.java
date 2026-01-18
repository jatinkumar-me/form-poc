package com.balavant.form_api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request to create a new submission")
public class SubmissionCreateRequest {
    
    @NotBlank(message = "Product ID is required")
    @Schema(description = "Product identifier", example = "timby-mtc-monoline")
    private String productId;
    
    @NotBlank(message = "Broker email is required")
    @Email(message = "Invalid email format")
    @Schema(description = "Broker email address", example = "broker@example.com")
    private String brokerEmail;
    
    @Schema(description = "Broker name", example = "John Doe")
    private String brokerName;
}
