package com.balavant.form_api.controller;

import java.util.Arrays;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.balavant.form_api.dto.ProductDto;
import com.balavant.form_api.dto.ReferenceItem;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/reference")
@CrossOrigin(origins = "*")
@Tag(name = "Reference Data", description = "Dropdown lists and validation data")
public class ReferenceDataController {
    
    @GetMapping("/products")
    @Operation(
        summary = "Get all available products",
        description = "Returns list of insurance products available for intake"
    )
    public ResponseEntity<List<ProductDto>> getProducts() {
        List<ProductDto> products = Arrays.asList(
            ProductDto.builder()
                .id("timby-mtc-monoline")
                .name("Timby — MTC Monoline (Admitted)")
                .category("TIMBY_INLAND_MARINE")
                .description("Motor Truck Cargo coverage for admitted carriers")
                .build(),
            ProductDto.builder()
                .id("timby-mtc-combo")
                .name("Timby — MTC + Commercial Auto APD (Combo)")
                .category("TIMBY_INLAND_MARINE")
                .description("Combined Motor Truck Cargo and Auto Physical Damage")
                .build(),
            ProductDto.builder()
                .id("timby-contractors-equipment")
                .name("Timby — Contractors Equipment")
                .category("TIMBY_INLAND_MARINE")
                .description("Equipment coverage for contractors")
                .build(),
            ProductDto.builder()
                .id("denovo-gl-product-recall")
                .name("De Novo — GL: Product Recall")
                .category("DE_NOVO_GL")
                .description("General Liability with Product Recall coverage")
                .build()
        );
        return ResponseEntity.ok(products);
    }
    
    @GetMapping("/coverage-types")
    @Operation(summary = "Get coverage types", description = "Returns available coverage type options")
    public ResponseEntity<List<ReferenceItem>> getCoverageTypes() {
        return ResponseEntity.ok(Arrays.asList(
            createRef("motor-truck-cargo", "Motor Truck Cargo"),
            createRef("auto-physical-damage", "Auto Physical Damage"),
            createRef("contractors-equipment", "Contractors Equipment"),
            createRef("general-liability", "General Liability"),
            createRef("product-recall", "Product Recall")
        ));
    }
    
    @GetMapping("/limits")
    @Operation(summary = "Get limit options", description = "Returns available coverage limit amounts")
    public ResponseEntity<List<ReferenceItem>> getLimits() {
        return ResponseEntity.ok(Arrays.asList(
            createRef("100000", "$100,000"),
            createRef("250000", "$250,000"),
            createRef("500000", "$500,000"),
            createRef("1000000", "$1,000,000"),
            createRef("2000000", "$2,000,000")
        ));
    }
    
    @GetMapping("/deductibles")
    @Operation(summary = "Get deductible options", description = "Returns available deductible amounts")
    public ResponseEntity<List<ReferenceItem>> getDeductibles() {
        return ResponseEntity.ok(Arrays.asList(
            createRef("500", "$500"),
            createRef("1000", "$1,000"),
            createRef("2500", "$2,500"),
            createRef("5000", "$5,000"),
            createRef("10000", "$10,000")
        ));
    }
    
    @GetMapping("/states")
    @Operation(summary = "Get US states", description = "Returns list of US state codes and names")
    public ResponseEntity<List<ReferenceItem>> getStates() {
        return ResponseEntity.ok(Arrays.asList(
            createRef("AL", "Alabama"),
            createRef("AK", "Alaska"),
            createRef("AZ", "Arizona"),
            createRef("AR", "Arkansas"),
            createRef("CA", "California"),
            createRef("CO", "Colorado"),
            createRef("CT", "Connecticut"),
            createRef("DE", "Delaware"),
            createRef("FL", "Florida"),
            createRef("GA", "Georgia"),
            createRef("HI", "Hawaii"),
            createRef("ID", "Idaho"),
            createRef("IL", "Illinois"),
            createRef("IN", "Indiana"),
            createRef("IA", "Iowa"),
            createRef("KS", "Kansas"),
            createRef("KY", "Kentucky"),
            createRef("LA", "Louisiana"),
            createRef("ME", "Maine"),
            createRef("MD", "Maryland"),
            createRef("MA", "Massachusetts"),
            createRef("MI", "Michigan"),
            createRef("MN", "Minnesota"),
            createRef("MS", "Mississippi"),
            createRef("MO", "Missouri"),
            createRef("MT", "Montana"),
            createRef("NE", "Nebraska"),
            createRef("NV", "Nevada"),
            createRef("NH", "New Hampshire"),
            createRef("NJ", "New Jersey"),
            createRef("NM", "New Mexico"),
            createRef("NY", "New York"),
            createRef("NC", "North Carolina"),
            createRef("ND", "North Dakota"),
            createRef("OH", "Ohio"),
            createRef("OK", "Oklahoma"),
            createRef("OR", "Oregon"),
            createRef("PA", "Pennsylvania"),
            createRef("RI", "Rhode Island"),
            createRef("SC", "South Carolina"),
            createRef("SD", "South Dakota"),
            createRef("TN", "Tennessee"),
            createRef("TX", "Texas"),
            createRef("UT", "Utah"),
            createRef("VT", "Vermont"),
            createRef("VA", "Virginia"),
            createRef("WA", "Washington"),
            createRef("WV", "West Virginia"),
            createRef("WI", "Wisconsin"),
            createRef("WY", "Wyoming")
        ));
    }
    
    @GetMapping("/territories")
    @Operation(summary = "Get territory options", description = "Returns operating territory options")
    public ResponseEntity<List<ReferenceItem>> getTerritories() {
        return ResponseEntity.ok(Arrays.asList(
            createRef("LOCAL", "Local"),
            createRef("REGIONAL", "Regional"),
            createRef("MULTISTATE", "Multistate"),
            createRef("NATIONWIDE", "Nationwide")
        ));
    }
    
    @GetMapping("/yes-no")
    @Operation(summary = "Get Yes/No options", description = "Returns Yes/No dropdown values")
    public ResponseEntity<List<ReferenceItem>> getYesNo() {
        return ResponseEntity.ok(Arrays.asList(
            createRef("Yes", "Yes"),
            createRef("No", "No")
        ));
    }
    
    private ReferenceItem createRef(String code, String label) {
        return ReferenceItem.builder()
            .code(code)
            .label(label)
            .value(code)
            .build();
    }
}
