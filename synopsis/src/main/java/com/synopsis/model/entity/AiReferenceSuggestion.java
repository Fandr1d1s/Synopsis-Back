package com.synopsis.model.entity;

import com.synopsis.model.enums.AiSuggestionStatus;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonSubTypes.Type;
import com.fasterxml.jackson.databind.JsonNode;
import com.vladmihalcea.hibernate.type.json.JsonBinaryType;

@Entity
@Table(name = "ai_reference_suggestions")
public class AiReferenceSuggestion {
    @Id
    private UUID id;
    
    @ManyToOne
    private Document document;
    @ManyToOne
    private DocumentVersion basedOnVersion; // На основе какой версии сделан анализ
    
    // --- Что и куда предложить ---
    private UUID targetBlockId; // ID блока, где найдена возможная цитата/упоминание
    @Type(JsonBinaryType.class)
    @Column(columnDefinition = "jsonb")
    private JsonNode targetExcerpt; // { "text": "...", "start": 10, "end": 25 }
    
    // --- Данные предлагаемой ссылки ---
    private String referenceType; // "article", "book", "web"
    @Type(JsonBinaryType.class)
    @Column(columnDefinition = "jsonb")
    private JsonNode referenceData; // Стандартизованные метаданные (DOI, авторы, название, год и т.д.)
    
    @Type(JsonBinaryType.class)
    @Column(columnDefinition = "jsonb")
    private JsonNode insertionContext; // Контекст: "inline_citation", "footnote", "bibliography_entry"
    
    // --- Информация о генерации ---
    private String aiModelId;
    private Double confidenceScore;
    @Enumerated(EnumType.STRING)
    private AiSuggestionStatus status; // PENDING, APPLIED, IGNORED, ERROR
    
    private LocalDateTime createdAt;
    private LocalDateTime userActionAt;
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
    public DocumentVersion getBasedOnVersion() {
        return basedOnVersion;
    }
    public void setBasedOnVersion(DocumentVersion basedOnVersion) {
        this.basedOnVersion = basedOnVersion;
    }
    public UUID getTargetBlockId() {
        return targetBlockId;
    }
    public void setTargetBlockId(UUID targetBlockId) {
        this.targetBlockId = targetBlockId;
    }
    public JsonNode getTargetExcerpt() {
        return targetExcerpt;
    }
    public void setTargetExcerpt(JsonNode targetExcerpt) {
        this.targetExcerpt = targetExcerpt;
    }
    public String getReferenceType() {
        return referenceType;
    }
    public void setReferenceType(String referenceType) {
        this.referenceType = referenceType;
    }
    public JsonNode getReferenceData() {
        return referenceData;
    }
    public void setReferenceData(JsonNode referenceData) {
        this.referenceData = referenceData;
    }
    public JsonNode getInsertionContext() {
        return insertionContext;
    }
    public void setInsertionContext(JsonNode insertionContext) {
        this.insertionContext = insertionContext;
    }
    public String getAiModelId() {
        return aiModelId;
    }
    public void setAiModelId(String aiModelId) {
        this.aiModelId = aiModelId;
    }
    public Double getConfidenceScore() {
        return confidenceScore;
    }
    public void setConfidenceScore(Double confidenceScore) {
        this.confidenceScore = confidenceScore;
    }
    public AiSuggestionStatus getStatus() {
        return status;
    }
    public void setStatus(AiSuggestionStatus status) {
        this.status = status;
    }
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    public LocalDateTime getUserActionAt() {
        return userActionAt;
    }
    public void setUserActionAt(LocalDateTime userActionAt) {
        this.userActionAt = userActionAt;
    }

    
}