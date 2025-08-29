package com.example.bankcards.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Запрос на перевод между картами")
public class TransferRequest {
    
    @NotNull(message = "ID карты отправителя не может быть пустым")
    @Schema(description = "ID карты с которой переводят", example = "1")
    private Long fromCardId;
    
    @NotNull(message = "ID карты получателя не может быть пустым")
    @Schema(description = "ID карты на которую переводят", example = "2")
    private Long toCardId;
    
    @NotNull(message = "Сумма перевода не может быть пустой")
    @Positive(message = "Сумма перевода должна быть положительной")
    @Schema(description = "Сумма перевода", example = "100.00")
    private BigDecimal amount;
    
    @Size(max = 255, message = "Описание не должно превышать 255 символов")
    @Schema(description = "Описание перевода", example = "Перевод между моими картами")
    private String description;
}

