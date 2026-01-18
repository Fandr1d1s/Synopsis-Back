package com.synopsis.model.dto;

import com.fasterxml.jackson.databind.JsonNode;
import com.synopsis.model.enums.DocumentStatus;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class DocumentDetailResponse {
    private UUID id;
    private String title;
    private String schemaVersion;
    private JsonNode content; // Используем JsonNode
    private JsonNode metadata; // Используем JsonNode
    private UUID ownerId;
    private String ownerName;
    private UUID updatedById;
    private String updatedByName;
    private DocumentStatus status;
    private Boolean isArchived;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}