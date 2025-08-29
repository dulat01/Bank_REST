package com.example.bankcards.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Запрос на создание карты")
public class CardRequest {
    
    @Future(message = "Дата истечения должна быть в будущем")
    @NotNull(message = "Дата истечения не может быть пустой")
    @Schema(description = "Дата истечения карты", example = "2028-12-31")
    private LocalDate expiryDate;
    
    @PositiveOrZero(message = "Начальный баланс должен быть положительным")
    @Schema(description = "Начальный баланс карты", example = "0.00")
    private BigDecimal initialBalance = BigDecimal.ZERO;
    
    @Schema(description = "ID владельца карты (только для админа)", example = "1")
    private Long ownerId;
}

