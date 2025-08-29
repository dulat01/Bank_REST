package com.example.bankcards.dto;

import com.example.bankcards.entity.Role;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Информация о пользователе")
public class UserResponse {
    
    @Schema(description = "Идентификатор пользователя", example = "1")
    private Long id;
    
    @Schema(description = "Имя пользователя", example = "user")
    private String username;
    
    @Schema(description = "Email адрес", example = "user@example.com")
    private String email;
    
    @Schema(description = "Имя", example = "Иван")
    private String firstName;
    
    @Schema(description = "Фамилия", example = "Иванов")
    private String lastName;
    
    @Schema(description = "Роль пользователя", example = "USER")
    private Role role;
    
    @Schema(description = "Активен ли пользователь", example = "true")
    private boolean enabled;
    
    @Schema(description = "Дата создания", example = "2024-01-01T12:00:00")
    private LocalDateTime createdAt;
    
    @Schema(description = "Дата последнего обновления", example = "2024-01-01T12:00:00")
    private LocalDateTime updatedAt;
}

