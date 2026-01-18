package com.synopsis.model.dto;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class DocumentCreateRequest {
    @NotBlank(message = "Title is required")
    private String title;
    
    private String schemaVersion = "1.1";
    private JsonNode content;
    private JsonNode metadata;
}