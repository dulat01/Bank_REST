package com.example.bankcards.service;

import com.example.bankcards.dto.CardRequest;
import com.example.bankcards.dto.CardResponse;
import com.example.bankcards.entity.*;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.util.CardNumberUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CardServiceTest {

    @Mock
    private CardRepository cardRepository;
    
    @Mock
    private UserRepository userRepository;
    
    @Mock
    private CardNumberUtil cardNumberUtil;
    
    @InjectMocks
    private CardService cardService;
    
    private User testUser;
    private CardRequest cardRequest;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L)
                .username("testuser")
                .email("test@example.com")
                .role(Role.USER)
                .build();

        cardRequest = new CardRequest();
        cardRequest.setExpiryDate(LocalDate.now().plusYears(2));
        cardRequest.setInitialBalance(new BigDecimal("100.00"));
    }

    @Test
    void createCard_ShouldReturnCardResponse_WhenDataIsValid() {
        // Given
        String cardNumber = "4000123456789012";
        String encryptedNumber = "encrypted123";
        String maskedNumber = "**** **** **** 9012";
        
        when(cardNumberUtil.generateCardNumber()).thenReturn(cardNumber);
        when(cardNumberUtil.encrypt(cardNumber)).thenReturn(encryptedNumber);
        when(cardNumberUtil.maskCardNumber(cardNumber)).thenReturn(maskedNumber);
        when(cardRepository.existsByCardNumber(encryptedNumber)).thenReturn(false);
        
        Card savedCard = Card.builder()
                .id(1L)
                .cardNumber(encryptedNumber)
                .maskedNumber(maskedNumber)
                .expiryDate(cardRequest.getExpiryDate())
                .status(CardStatus.ACTIVE)
                .balance(cardRequest.getInitialBalance())
                .owner(testUser)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        
        when(cardRepository.save(any(Card.class))).thenReturn(savedCard);

        // When
        CardResponse result = cardService.createCard(cardRequest, testUser);

        // Then
        assertNotNull(result);
        assertEquals(savedCard.getId(), result.getId());
        assertEquals(maskedNumber, result.getMaskedNumber());
        assertEquals(cardRequest.getExpiryDate(), result.getExpiryDate());
        assertEquals(CardStatus.ACTIVE, result.getStatus());
        assertEquals(cardRequest.getInitialBalance(), result.getBalance());
        
        verify(cardNumberUtil).generateCardNumber();
        verify(cardNumberUtil).encrypt(cardNumber);
        verify(cardNumberUtil).maskCardNumber(cardNumber);
        verify(cardRepository).existsByCardNumber(encryptedNumber);
        verify(cardRepository).save(any(Card.class));
    }

    @Test
    void createCard_ShouldGenerateNewCardNumber_WhenNumberExists() {
        // Given
        String firstNumber = "4000123456789012";
        String secondNumber = "4000123456789013";
        String encryptedFirst = "encrypted123";
        String encryptedSecond = "encrypted124";
        String maskedNumber = "**** **** **** 9013";
        
        when(cardNumberUtil.generateCardNumber())
                .thenReturn(firstNumber)
                .thenReturn(secondNumber);
        when(cardNumberUtil.encrypt(firstNumber)).thenReturn(encryptedFirst);
        when(cardNumberUtil.encrypt(secondNumber)).thenReturn(encryptedSecond);
        when(cardNumberUtil.maskCardNumber(secondNumber)).thenReturn(maskedNumber);
        when(cardRepository.existsByCardNumber(encryptedFirst)).thenReturn(true);
        when(cardRepository.existsByCardNumber(encryptedSecond)).thenReturn(false);
        
        Card savedCard = Card.builder()
                .id(1L)
                .cardNumber(encryptedSecond)
                .maskedNumber(maskedNumber)
                .expiryDate(cardRequest.getExpiryDate())
                .status(CardStatus.ACTIVE)
                .balance(cardRequest.getInitialBalance())
                .owner(testUser)
                .createdAt(LocalDateTime.now())
                .build();
        
        when(cardRepository.save(any(Card.class))).thenReturn(savedCard);

        // When
        CardResponse result = cardService.createCard(cardRequest, testUser);

        // Then
        assertNotNull(result);
        assertEquals(maskedNumber, result.getMaskedNumber());
        
        verify(cardNumberUtil, times(2)).generateCardNumber();
        verify(cardRepository).existsByCardNumber(encryptedFirst);
        verify(cardRepository).existsByCardNumber(encryptedSecond);
    }
}
