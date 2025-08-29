package com.example.bankcards.exception;

public class EntityNotFoundException extends RuntimeException {
    
    public EntityNotFoundException(String message) {
        super(message);
    }
    
    public EntityNotFoundException(String entity, Long id) {
        super(String.format("%s с ID %d не найден", entity, id));
    }
    
    public EntityNotFoundException(String entity, String identifier) {
        super(String.format("%s с идентификатором '%s' не найден", entity, identifier));
    }
}

