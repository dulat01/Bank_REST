package com.example.bankcards.dto;

import com.example.bankcards.entity.CardStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Информация о карте")
public class CardResponse {
    
    @Schema(description = "Идентификатор карты", example = "1")
    private Long id;
    
    @Schema(description = "Маскированный номер карты", example = "**** **** **** 1234")
    private String maskedNumber;
    
    @Schema(description = "Дата истечения", example = "2028-12-31")
    private LocalDate expiryDate;
    
    @Schema(description = "Статус карты", example = "ACTIVE")
    private CardStatus status;
    
    @Schema(description = "Баланс карты", example = "1500.00")
    private BigDecimal balance;
    
    @Schema(description = "Информация о владельце")
    private UserResponse owner;
    
    @Schema(description = "Дата создания", example = "2024-01-01T12:00:00")
    private LocalDateTime createdAt;
    
    @Schema(description = "Дата последнего обновления", example = "2024-01-01T12:00:00")
    private LocalDateTime updatedAt;
}

