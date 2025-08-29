package com.example.bankcards.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CardNumberUtilTest {

    private CardNumberUtil cardNumberUtil;

    @BeforeEach
    void setUp() {
        cardNumberUtil = new CardNumberUtil();
    }

    @Test
    void encrypt_ShouldReturnDifferentString_WhenCalled() {
        String cardNumber = "4000123456789012";
        String encrypted = cardNumberUtil.encrypt(cardNumber);
        
        assertNotNull(encrypted);
        assertNotEquals(cardNumber, encrypted);
        assertTrue(encrypted.length() > 0);
    }

    @Test
    void decrypt_ShouldReturnOriginalString_WhenDecryptingEncryptedString() {
        String originalCardNumber = "4000123456789012";
        String encrypted = cardNumberUtil.encrypt(originalCardNumber);
        String decrypted = cardNumberUtil.decrypt(encrypted);
        
        assertEquals(originalCardNumber, decrypted);
    }

    @Test
    void maskCardNumber_ShouldReturnMaskedFormat_WhenCardNumberIsValid() {
        String cardNumber = "4000123456789012";
        String masked = cardNumberUtil.maskCardNumber(cardNumber);
        
        assertEquals("**** **** **** 9012", masked);
    }

    @Test
    void maskCardNumber_ShouldReturnStars_WhenCardNumberIsShort() {
        String shortNumber = "123";
        String masked = cardNumberUtil.maskCardNumber(shortNumber);
        
        assertEquals("****", masked);
    }

    @Test
    void maskCardNumber_ShouldReturnStars_WhenCardNumberIsNull() {
        String masked = cardNumberUtil.maskCardNumber(null);
        
        assertEquals("****", masked);
    }

    @Test
    void generateCardNumber_ShouldReturnValidFormat() {
        String cardNumber = cardNumberUtil.generateCardNumber();
        
        assertNotNull(cardNumber);
        assertEquals(16, cardNumber.length());
        assertTrue(cardNumber.startsWith("4000"));
        assertTrue(cardNumber.matches("\\d{16}"));
    }

    @Test
    void generateCardNumber_ShouldReturnDifferentNumbers_WhenCalledMultipleTimes() {
        String cardNumber1 = cardNumberUtil.generateCardNumber();
        String cardNumber2 = cardNumberUtil.generateCardNumber();
        
        assertNotEquals(cardNumber1, cardNumber2);
    }

    @Test
    void isValidCardNumber_ShouldReturnTrue_ForValidNumbers() {
        // Тестовые номера карт, соответствующие алгоритму Луна
        assertTrue(cardNumberUtil.isValidCardNumber("4000000000000002"));
        assertTrue(cardNumberUtil.isValidCardNumber("5555555555554444"));
    }

    @Test
    void isValidCardNumber_ShouldReturnFalse_ForInvalidNumbers() {
        assertFalse(cardNumberUtil.isValidCardNumber("1234567890123456"));
        assertFalse(cardNumberUtil.isValidCardNumber("4000000000000001"));
        assertFalse(cardNumberUtil.isValidCardNumber(null));
        assertFalse(cardNumberUtil.isValidCardNumber(""));
        assertFalse(cardNumberUtil.isValidCardNumber("123")); // Слишком короткий
        assertFalse(cardNumberUtil.isValidCardNumber("12345678901234567890")); // Слишком длинный
    }
}

