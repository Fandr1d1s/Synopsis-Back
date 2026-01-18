package com.synopsis.model.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonSubTypes.Type;
import com.fasterxml.jackson.databind.JsonNode;
import com.vladmihalcea.hibernate.type.json.JsonBinaryType;

@Entity
@Table(name = "document_versions")
@org.hibernate.annotations.TypeDef(name = "jsonb", typeClass = JsonBinaryType.class)
public class DocumentVersion {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "document_id")
    private Document document;

    @Column(name = "based_on_version_id")
    private UUID basedOnVersionId;

    @Column(name = "version_number")
    private Integer versionNumber;

    @ManyToOne
    @JoinColumn(name = "created_by")
    private User createdBy;

    @Type(JsonBinaryType.class)
    @Column(columnDefinition = "jsonb")
    private JsonNode content;
    // Полный snapshot JSON для этой версии

    @Type(JsonBinaryType.class)
    @Column(columnDefinition = "jsonb", name = "change_summary")
    private JsonNode changeSummary;
    // Формат: { "addedBlocks": [...], "updatedBlocks": [...], "removedBlocks": [...] }

    private String changeDescription;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public Document getDocument() {
        return document;
    }

    public void setDocument(Document document) {
        this.document = document;
    }

    public UUID getBasedOnVersionId() {
        return basedOnVersionId;
    }

    public void setBasedOnVersionId(UUID basedOnVersionId) {
        this.basedOnVersionId = basedOnVersionId;
    }

    public Integer getVersionNumber() {
        return versionNumber;
    }

    public void setVersionNumber(Integer versionNumber) {
        this.versionNumber = versionNumber;
    }

    public User getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(User createdBy) {
        this.createdBy = createdBy;
    }

    public JsonNode getContent() {
        return content;
    }

    public void setContent(JsonNode content) {
        this.content = content;
    }

    public JsonNode getChangeSummary() {
        return changeSummary;
    }

    public void setChangeSummary(JsonNode changeSummary) {
        this.changeSummary = changeSummary;
    }

    public String getChangeDescription() {
        return changeDescription;
    }

    public void setChangeDescription(String changeDescription) {
        this.changeDescription = changeDescription;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    
}
