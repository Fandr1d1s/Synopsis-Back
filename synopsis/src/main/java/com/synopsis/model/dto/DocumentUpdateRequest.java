package com.synopsis.model.dto;

import com.synopsis.model.enums.DocumentStatus;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.constraints.NotBlank;

public class DocumentUpdateRequest {
    @NotBlank(message = "Title is required")
    private String title;
    
    private JsonNode content;
    private JsonNode metadata;
    private DocumentStatus status;
    private Boolean isArchived;
    public String getTitle() {
        return title;
    }
    public void setTitle(String title) {
        this.title = title;
    }
    public JsonNode getContent() {
        return content;
    }
    public void setContent(JsonNode content) {
        this.content = content;
    }
    public JsonNode getMetadata() {
        return metadata;
    }
    public void setMetadata(JsonNode metadata) {
        this.metadata = metadata;
    }
    public DocumentStatus getStatus() {
        return status;
    }
    public void setStatus(DocumentStatus status) {
        this.status = status;
    }
    public Boolean getIsArchived() {
        return isArchived;
    }
    public void setIsArchived(Boolean isArchived) {
        this.isArchived = isArchived;
    }

    
}