package com.synopsis.model.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class UserResponse {
    private String id;
    private String email;
    private String fullName;
    private String role;
    private LocalDateTime createdAt;
}