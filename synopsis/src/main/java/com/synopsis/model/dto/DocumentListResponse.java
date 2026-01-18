package com.synopsis.model.dto;

import lombok.Data;
import java.util.List;

@Data
public class DocumentListResponse {
    private List<DocumentResponse> documents;
    private int total;
    private int page;
    private int pageSize;
}