package com.synopsis.controller;

import com.synopsis.model.dto.*;
import com.synopsis.service.DocumentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/documents")
@RequiredArgsConstructor
public class DocumentController {
    
    private final DocumentService documentService;
    
    // Создать документ
    @PostMapping
    public ResponseEntity<DocumentResponse> createDocument(
            @Valid @RequestBody DocumentCreateRequest request) {
        DocumentResponse response = documentService.createDocument(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    // Получить список документов пользователя
    @GetMapping
    public ResponseEntity<DocumentListResponse> getUserDocuments(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String title) {
        
        if (page < 0) page = 0;
        if (size < 1) size = 10;
        if (size > 100) size = 100; // Ограничение на размер страницы
        
        DocumentListResponse response = documentService.getUserDocuments(page, size, title);
        return ResponseEntity.ok(response);
    }
    
    // Получить документ по ID
    @GetMapping("/{id}")
    @PreAuthorize("@documentService.isDocumentOwner(#id)")
    public ResponseEntity<DocumentResponse> getDocument(@PathVariable UUID id) {
        DocumentResponse response = documentService.getDocumentById(id);
        return ResponseEntity.ok(response);
    }
    
    // Обновить документ
    @PutMapping("/{id}")
    @PreAuthorize("@documentService.isDocumentOwner(#id)")
    public ResponseEntity<DocumentResponse> updateDocument(
            @PathVariable UUID id,
            @Valid @RequestBody DocumentUpdateRequest request) {
        DocumentResponse response = documentService.updateDocument(id, request);
        return ResponseEntity.ok(response);
    }
    
    // Удалить документ
    @DeleteMapping("/{id}")
    @PreAuthorize("@documentService.isDocumentOwner(#id)")
    public ResponseEntity<?> deleteDocument(@PathVariable UUID id) {
        documentService.deleteDocument(id);
        return ResponseEntity.ok("Document deleted successfully");
    }
    
    // Экспорт документа
    @PostMapping("/{id}/export")
    @PreAuthorize("@documentService.isDocumentOwner(#id)")
    public ResponseEntity<String> exportDocument(
            @PathVariable UUID id,
            @RequestParam(defaultValue = "json") String format) {
        
        String exportedContent = documentService.exportDocument(id, format);
        
        HttpHeaders headers = new HttpHeaders();
        MediaType mediaType;
        String filename;
        
        switch (format.toLowerCase()) {
            case "json":
                mediaType = MediaType.APPLICATION_JSON;
                filename = "document.json";
                break;
            case "html":
                mediaType = MediaType.TEXT_HTML;
                filename = "document.html";
                break;
            case "pdf":
                mediaType = MediaType.APPLICATION_PDF;
                filename = "document.pdf";
                break;
            case "text":
            default:
                mediaType = MediaType.TEXT_PLAIN;
                filename = "document.txt";
        }
        
        headers.setContentType(mediaType);
        headers.setContentDispositionFormData("attachment", filename);
        
        return new ResponseEntity<>(exportedContent, headers, HttpStatus.OK);
    }
    
    // Дополнительный эндпоинт для быстрого экспорта через GET
    @GetMapping("/{id}/export")
    @PreAuthorize("@documentService.isDocumentOwner(#id)")
    public ResponseEntity<String> exportDocumentGet(
            @PathVariable UUID id,
            @RequestParam(defaultValue = "json") String format) {
        return exportDocument(id, format);
    }
}