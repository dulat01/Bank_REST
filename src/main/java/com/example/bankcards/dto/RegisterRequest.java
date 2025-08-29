package com.example.bankcards.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Запрос на регистрацию пользователя")
public class RegisterRequest {
    
    @NotBlank(message = "Имя пользователя не может быть пустым")
    @Size(min = 3, max = 50, message = "Имя пользователя должно быть от 3 до 50 символов")
    @Schema(description = "Имя пользователя", example = "newuser")
    private String username;
    
    @NotBlank(message = "Email не может быть пустым")
    @Email(message = "Некорректный формат email")
    @Schema(description = "Email адрес", example = "newuser@example.com")
    private String email;
    
    @NotBlank(message = "Пароль не может быть пустым")
    @Size(min = 6, message = "Пароль должен быть не менее 6 символов")
    @Schema(description = "Пароль", example = "password123")
    private String password;
    
    @NotBlank(message = "Имя не может быть пустым")
    @Size(max = 50, message = "Имя должно быть не более 50 символов")
    @Schema(description = "Имя", example = "Иван")
    private String firstName;
    
    @NotBlank(message = "Фамилия не может быть пустой")
    @Size(max = 50, message = "Фамилия должна быть не более 50 символов")
    @Schema(description = "Фамилия", example = "Иванов")
    private String lastName;
}

