package com.example.bankcards.dto;

import com.example.bankcards.entity.CardStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Future;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Запрос на обновление карты")
public class CardUpdateRequest {
    
    @Future(message = "Дата истечения должна быть в будущем")
    @Schema(description = "Новая дата истечения карты", example = "2028-12-31")
    private LocalDate expiryDate;
    
    @Schema(description = "Новый статус карты", example = "BLOCKED")
    private CardStatus status;
}

