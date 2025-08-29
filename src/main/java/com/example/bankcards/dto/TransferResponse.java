package com.example.bankcards.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Информация о переводе")
public class TransferResponse {
    
    @Schema(description = "Идентификатор перевода", example = "1")
    private Long id;
    
    @Schema(description = "Карта отправителя")
    private CardResponse fromCard;
    
    @Schema(description = "Карта получателя")
    private CardResponse toCard;
    
    @Schema(description = "Сумма перевода", example = "100.00")
    private BigDecimal amount;
    
    @Schema(description = "Описание перевода", example = "Перевод между моими картами")
    private String description;
    
    @Schema(description = "Дата создания перевода", example = "2024-01-01T12:00:00")
    private LocalDateTime createdAt;
}

