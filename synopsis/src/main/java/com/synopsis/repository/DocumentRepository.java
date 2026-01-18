package com.synopsis.repository;

import com.synopsis.model.entity.Document;
import com.synopsis.model.entity.User;
import com.synopsis.model.enums.DocumentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DocumentRepository extends JpaRepository<Document, UUID> {
    
    // Найти все документы пользователя (с пагинацией)
    Page<Document> findByOwnerAndStatusNot(User owner, DocumentStatus status, Pageable pageable);
    
    // Найти документы по статусу
    List<Document> findByOwnerAndStatus(User owner, DocumentStatus status);
    
    // Поиск по названию (регистронезависимый)
    @Query("SELECT d FROM Document d WHERE d.owner = :owner AND LOWER(d.title) LIKE LOWER(CONCAT('%', :title, '%')) AND d.status != :status")
    Page<Document> findByOwnerAndTitleContainingIgnoreCase(
            @Param("owner") User owner,
            @Param("title") String title,
            @Param("status") DocumentStatus status,
            Pageable pageable);
    
    // Проверить, существует ли документ у пользователя
    boolean existsByIdAndOwner(UUID id, User owner);
    
    // Получить документ с проверкой владельца
    Optional<Document> findByIdAndOwner(UUID id, User owner);
    
    // Получить документ по ID без проверки владельца (для админов)
    Optional<Document> findById(UUID id);
    
    // Найти все документы, которые не удалены
    Page<Document> findByStatusNot(DocumentStatus status, Pageable pageable);
}