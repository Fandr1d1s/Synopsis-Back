package com.synopsis.model.dto;

import lombok.Data;
import java.util.List;

@Data
public class DocumentListWrapper {
    private List<DocumentListResponse> documents;
    private int total;
    private int page;
    private int pageSize;
    private int totalPages;
}