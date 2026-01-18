package com.synopsis.model.entity;

import com.synopsis.model.enums.SuggestionStatus;
import com.synopsis.model.enums.SuggestionType;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonSubTypes.Type;
import com.fasterxml.jackson.databind.JsonNode;
import com.vladmihalcea.hibernate.type.json.JsonBinaryType;

@Entity
@Table(name = "suggestions")
public class Suggestion {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @ManyToOne
    @JoinColumn(name = "document_id")
    private Document document;
    
    @ManyToOne
    @JoinColumn(name = "author_id")
    private User author; // Соавтор
    
    @Enumerated(EnumType.STRING)
    private SuggestionStatus status; // PENDING, ACCEPTED, REJECTED, WITHDRAWN
    
    @Enumerated(EnumType.STRING)
    private SuggestionType type; // INSERT, DELETE, REPLACE, FORMAT
    
    @Type(JsonBinaryType.class)
    @Column(columnDefinition = "jsonb")
    private JsonNode targetRange; // { "blockId": "...", "startOffset": 0, "endOffset": 5 }
    
    @Column(columnDefinition = "TEXT")
    private String currentText; // Текст для замены/удаления (опционально)
    
    @Column(columnDefinition = "TEXT")
    private String suggestedText; // Новый текст
    
    private String comment;
    
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    @ManyToOne
    private User resolvedBy;
    private LocalDateTime resolvedAt;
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
    public User getAuthor() {
        return author;
    }
    public void setAuthor(User author) {
        this.author = author;
    }
    public SuggestionStatus getStatus() {
        return status;
    }
    public void setStatus(SuggestionStatus status) {
        this.status = status;
    }
    public SuggestionType getType() {
        return type;
    }
    public void setType(SuggestionType type) {
        this.type = type;
    }
    public JsonNode getTargetRange() {
        return targetRange;
    }
    public void setTargetRange(JsonNode targetRange) {
        this.targetRange = targetRange;
    }
    public String getCurrentText() {
        return currentText;
    }
    public void setCurrentText(String currentText) {
        this.currentText = currentText;
    }
    public String getSuggestedText() {
        return suggestedText;
    }
    public void setSuggestedText(String suggestedText) {
        this.suggestedText = suggestedText;
    }
    public String getComment() {
        return comment;
    }
    public void setComment(String comment) {
        this.comment = comment;
    }
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    public User getResolvedBy() {
        return resolvedBy;
    }
    public void setResolvedBy(User resolvedBy) {
        this.resolvedBy = resolvedBy;
    }
    public LocalDateTime getResolvedAt() {
        return resolvedAt;
    }
    public void setResolvedAt(LocalDateTime resolvedAt) {
        this.resolvedAt = resolvedAt;
    }

    
}