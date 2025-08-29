package com.example.bankcards.exception;

import java.math.BigDecimal;

public class InsufficientFundsException extends BusinessException {
    
    public InsufficientFundsException(BigDecimal balance, BigDecimal amount) {
        super(String.format("Недостаточно средств. Баланс: %s, требуется: %s", balance, amount));
    }
}

