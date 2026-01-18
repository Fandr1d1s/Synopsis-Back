package com.synopsis.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.synopsis.model.dto.*;
import com.synopsis.model.entity.Document;
import com.synopsis.model.entity.User;
import com.synopsis.model.enums.DocumentStatus;
import com.synopsis.repository.DocumentRepository;
import com.synopsis.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class DocumentService {
    
    private final DocumentRepository documentRepository;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;
    
    // Получить текущего пользователя
    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
    
    // Создать документ
    @Transactional
    public DocumentDetailResponse createDocument(DocumentCreateRequest request) {
        User currentUser = getCurrentUser();
        
        Document document = new Document();
        document.setTitle(request.getTitle());
        document.setSchemaVersion(request.getSchemaVersion());
        document.setContent(request.getContent() != null ? 
                request.getContent() : createEmptyContent());
        document.setMetadata(request.getMetadata() != null ? 
                request.getMetadata() : objectMapper.createObjectNode());
        document.setOwner(currentUser);
        document.setUpdatedBy(currentUser);
        document.setStatus(DocumentStatus.DRAFT);
        document.setArchived(false);
        document.setCreatedAt(LocalDateTime.now());
        document.setUpdatedAt(LocalDateTime.now());
        
        Document savedDocument = documentRepository.save(document);
        log.info("Document created with id: {}", savedDocument.getId());
        
        return convertToDetailResponse(savedDocument);
    }
    
    // Получить список документов пользователя (БЕЗ контента)
    public DocumentListWrapper getUserDocuments(int page, int size, String title) {
        User currentUser = getCurrentUser();
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "updatedAt"));
        
        Page<Document> documentPage;
        if (title != null && !title.trim().isEmpty()) {
            documentPage = documentRepository.findByOwnerAndTitleContainingIgnoreCase(
                    currentUser, title, DocumentStatus.DELETED, pageable);
        } else {
            documentPage = documentRepository.findByOwnerAndStatusNot(
                    currentUser, DocumentStatus.DELETED, pageable);
        }
        
        List<DocumentListResponse> documents = documentPage.getContent()
                .stream()
                .map(this::convertToListResponse)
                .collect(Collectors.toList());
        
        DocumentListWrapper wrapper = new DocumentListWrapper();
        wrapper.setDocuments(documents);
        wrapper.setTotal((int) documentPage.getTotalElements());
        wrapper.setPage(page);
        wrapper.setPageSize(size);
        wrapper.setTotalPages(documentPage.getTotalPages());
        
        return wrapper;
    }
    
    // Получить документ по ID (С контентом)
    public DocumentDetailResponse getDocumentById(UUID id) {
        User currentUser = getCurrentUser();
        Document document = documentRepository.findByIdAndOwner(id, currentUser)
                .orElseThrow(() -> new RuntimeException("Document not found or access denied"));
        
        return convertToDetailResponse(document);
    }
    
    // Обновить документ
    @Transactional
    public DocumentDetailResponse updateDocument(UUID id, DocumentUpdateRequest request) {
        User currentUser = getCurrentUser();
        Document document = documentRepository.findByIdAndOwner(id, currentUser)
                .orElseThrow(() -> new RuntimeException("Document not found or access denied"));
        
        // Проверка, что документ не архивирован
        if (document.isArchived()) {
            throw new RuntimeException("Cannot update archived document");
        }
        
        // Обновление полей
        if (request.getTitle() != null) {
            document.setTitle(request.getTitle());
        }
        
        if (request.getContent() != null) {
            document.setContent(request.getContent());
        }
        
        if (request.getMetadata() != null) {
            document.setMetadata(request.getMetadata());
        }
        
        if (request.getStatus() != null) {
            document.setStatus(request.getStatus());
        }
        
        if (request.getIsArchived() != null) {
            document.setArchived(request.getIsArchived());
        }
        
        document.setUpdatedBy(currentUser);
        document.setUpdatedAt(LocalDateTime.now());
        
        Document updatedDocument = documentRepository.save(document);
        log.info("Document updated with id: {}", updatedDocument.getId());
        
        return convertToDetailResponse(updatedDocument);
    }
    
    // Удалить документ (soft delete)
    @Transactional
    public void deleteDocument(UUID id) {
        User currentUser = getCurrentUser();
        Document document = documentRepository.findByIdAndOwner(id, currentUser)
                .orElseThrow(() -> new RuntimeException("Document not found or access denied"));
        
        document.setStatus(DocumentStatus.DELETED);
        document.setUpdatedAt(LocalDateTime.now());
        document.setUpdatedBy(currentUser);
        
        documentRepository.save(document);
        log.info("Document marked as deleted with id: {}", id);
    }
    
    // Экспорт документа
    public String exportDocument(UUID id, String format) {
        User currentUser = getCurrentUser();
        Document document = documentRepository.findByIdAndOwner(id, currentUser)
                .orElseThrow(() -> new RuntimeException("Document not found or access denied"));
        
        try {
            String exportFormat = format != null ? format.toLowerCase() : "json";
            
            switch (exportFormat) {
                case "json":
                    return objectMapper.writeValueAsString(convertToDetailResponse(document));
                case "text":
                    return extractTextFromContent(document.getContent());
                case "html":
                    return convertToHtml(document);
                case "pdf":
                    throw new UnsupportedOperationException("PDF export not implemented yet");
                default:
                    throw new IllegalArgumentException("Unsupported export format: " + format);
            }
        } catch (Exception e) {
            log.error("Error exporting document: {}", e.getMessage());
            throw new RuntimeException("Export failed: " + e.getMessage());
        }
    }
    
    // Проверка прав доступа (для @PreAuthorize)
    public boolean isDocumentOwner(UUID documentId) {
        try {
            User currentUser = getCurrentUser();
            return documentRepository.existsByIdAndOwner(documentId, currentUser);
        } catch (Exception e) {
            return false;
        }
    }
    
    // Вспомогательные методы
    
    // Конвертация для списка (БЕЗ контента)
    private DocumentListResponse convertToListResponse(Document document) {
        DocumentListResponse response = new DocumentListResponse();
        response.setId(document.getId());
        response.setTitle(document.getTitle());
        response.setSchemaVersion(document.getSchemaVersion());
        // НЕ включаем content и metadata
        response.setOwnerId(document.getOwner().getId());
        response.setOwnerName(document.getOwner().getFullName());
        response.setUpdatedById(document.getUpdatedBy() != null ? 
                document.getUpdatedBy().getId() : null);
        response.setUpdatedByName(document.getUpdatedBy() != null ? 
                document.getUpdatedBy().getFullName() : null);
        response.setStatus(document.getStatus());
        response.setIsArchived(document.isArchived());
        response.setCreatedAt(document.getCreatedAt());
        response.setUpdatedAt(document.getUpdatedAt());
        return response;
    }
    
    // Конвертация для детального просмотра (С контентом)
    private DocumentDetailResponse convertToDetailResponse(Document document) {
        DocumentDetailResponse response = new DocumentDetailResponse();
        response.setId(document.getId());
        response.setTitle(document.getTitle());
        response.setSchemaVersion(document.getSchemaVersion());
        response.setContent(document.getContent());
        response.setMetadata(document.getMetadata());
        response.setOwnerId(document.getOwner().getId());
        response.setOwnerName(document.getOwner().getFullName());
        response.setUpdatedById(document.getUpdatedBy() != null ? 
                document.getUpdatedBy().getId() : null);
        response.setUpdatedByName(document.getUpdatedBy() != null ? 
                document.getUpdatedBy().getFullName() : null);
        response.setStatus(document.getStatus());
        response.setIsArchived(document.isArchived());
        response.setCreatedAt(document.getCreatedAt());
        response.setUpdatedAt(document.getUpdatedAt());
        return response;
    }
    
    private JsonNode createEmptyContent() {
        try {
            return objectMapper.readTree("""
                {
                    "documentId": null,
                    "root": [],
                    "blocks": {}
                }
                """);
        } catch (Exception e) {
            return objectMapper.createObjectNode();
        }
    }
    
    private String extractTextFromContent(JsonNode content) {
        try {
            StringBuilder text = new StringBuilder();
            if (content.has("blocks")) {
                JsonNode blocks = content.get("blocks");
                blocks.fieldNames().forEachRemaining(blockId -> {
                    JsonNode block = blocks.get(blockId);
                    if (block.has("text")) {
                        text.append(block.get("text").asText()).append("\n");
                    }
                });
            }
            return text.toString();
        } catch (Exception e) {
            return "Failed to extract text";
        }
    }
    
    private String convertToHtml(Document document) {
        try {
            StringBuilder html = new StringBuilder();
            html.append("<!DOCTYPE html>\n");
            html.append("<html>\n");
            html.append("<head>\n");
            html.append("<title>").append(document.getTitle()).append("</title>\n");
            html.append("<meta charset=\"UTF-8\">\n");
            html.append("<style>\n");
            html.append("body { font-family: Arial, sans-serif; margin: 40px; }\n");
            html.append("h1 { color: #333; }\n");
            html.append(".content { line-height: 1.6; }\n");
            html.append("</style>\n");
            html.append("</head>\n");
            html.append("<body>\n");
            html.append("<h1>").append(document.getTitle()).append("</h1>\n");
            html.append("<div class=\"content\">\n");
            html.append(extractTextFromContent(document.getContent()).replace("\n", "<br>\n"));
            html.append("</div>\n");
            html.append("<hr>\n");
            html.append("<p><small>Exported on ").append(LocalDateTime.now()).append("</small></p>\n");
            html.append("</body>\n");
            html.append("</html>\n");
            return html.toString();
        } catch (Exception e) {
            return "<html><body><h1>Export Error</h1></body></html>";
        }
    }
}