package com.synopsis.model.dto;

import com.synopsis.model.enums.DocumentStatus;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class DocumentListResponse {
    private UUID id;
    private String title;
    private String schemaVersion;
    private UUID ownerId;
    private String ownerName;
    private UUID updatedById;
    private String updatedByName;
    private DocumentStatus status;
    private Boolean isArchived;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}