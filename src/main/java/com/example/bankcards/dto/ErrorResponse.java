package com.example.bankcards.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Ответ с ошибкой")
public class ErrorResponse {
    
    @Schema(description = "Временная метка", example = "2024-01-01T12:00:00")
    private LocalDateTime timestamp;
    
    @Schema(description = "HTTP статус", example = "400")
    private int status;
    
    @Schema(description = "Название ошибки", example = "Bad Request")
    private String error;
    
    @Schema(description = "Сообщение об ошибке", example = "Неверные данные запроса")
    private String message;
    
    @Schema(description = "Путь запроса", example = "/api/cards")
    private String path;
    
    @Schema(description = "Детали ошибок валидации")
    private List<ValidationError> validationErrors;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Ошибка валидации")
    public static class ValidationError {
        
        @Schema(description = "Поле с ошибкой", example = "username")
        private String field;
        
        @Schema(description = "Сообщение об ошибке", example = "Поле не может быть пустым")
        private String message;
    }
}

