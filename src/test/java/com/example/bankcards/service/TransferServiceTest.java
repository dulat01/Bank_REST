package com.example.bankcards.service;

import com.example.bankcards.dto.TransferRequest;
import com.example.bankcards.dto.TransferResponse;
import com.example.bankcards.entity.*;
import com.example.bankcards.exception.BusinessException;
import com.example.bankcards.exception.InsufficientFundsException;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.TransferRepository;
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
class TransferServiceTest {

    @Mock
    private TransferRepository transferRepository;
    
    @Mock
    private CardRepository cardRepository;
    
    @Mock
    private CardService cardService;
    
    @InjectMocks
    private TransferService transferService;
    
    private User testUser;
    private Card fromCard;
    private Card toCard;
    private TransferRequest transferRequest;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L)
                .username("testuser")
                .email("test@example.com")
                .role(Role.USER)
                .build();

        fromCard = Card.builder()
                .id(1L)
                .maskedNumber("**** **** **** 1234")
                .expiryDate(LocalDate.now().plusYears(2))
                .status(CardStatus.ACTIVE)
                .balance(new BigDecimal("1000.00"))
                .owner(testUser)
                .createdAt(LocalDateTime.now())
                .build();

        toCard = Card.builder()
                .id(2L)
                .maskedNumber("**** **** **** 5678")
                .expiryDate(LocalDate.now().plusYears(3))
                .status(CardStatus.ACTIVE)
                .balance(new BigDecimal("500.00"))
                .owner(testUser)
                .createdAt(LocalDateTime.now())
                .build();

        transferRequest = new TransferRequest(
                1L,
                2L,
                new BigDecimal("100.00"),
                "Test transfer"
        );
    }

    @Test
    void createTransfer_ShouldReturnTransferResponse_WhenDataIsValid() {
        // Given
        when(cardService.findCardByIdAndOwner(1L, testUser)).thenReturn(fromCard);
        when(cardService.findCardByIdAndOwner(2L, testUser)).thenReturn(toCard);
        
        Transfer savedTransfer = Transfer.builder()
                .id(1L)
                .fromCard(fromCard)
                .toCard(toCard)
                .amount(transferRequest.getAmount())
                .description(transferRequest.getDescription())
                .createdAt(LocalDateTime.now())
                .build();
        
        when(transferRepository.save(any(Transfer.class))).thenReturn(savedTransfer);

        // When
        TransferResponse result = transferService.createTransfer(transferRequest, testUser);

        // Then
        assertNotNull(result);
        assertEquals(savedTransfer.getId(), result.getId());
        assertEquals(transferRequest.getAmount(), result.getAmount());
        assertEquals(transferRequest.getDescription(), result.getDescription());
        
        // Проверяем, что балансы изменились
        assertEquals(new BigDecimal("900.00"), fromCard.getBalance());
        assertEquals(new BigDecimal("600.00"), toCard.getBalance());
        
        verify(cardService).findCardByIdAndOwner(1L, testUser);
        verify(cardService).findCardByIdAndOwner(2L, testUser);
        verify(cardRepository).save(fromCard);
        verify(cardRepository).save(toCard);
        verify(transferRepository).save(any(Transfer.class));
    }

    @Test
    void createTransfer_ShouldThrowBusinessException_WhenSameCard() {
        // Given
        transferRequest.setToCardId(1L); // Same as fromCardId
        when(cardService.findCardByIdAndOwner(1L, testUser)).thenReturn(fromCard);

        // When & Then
        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> transferService.createTransfer(transferRequest, testUser)
        );
        
        assertEquals("Нельзя переводить средства на ту же карту", exception.getMessage());
    }

    @Test
    void createTransfer_ShouldThrowBusinessException_WhenFromCardBlocked() {
        // Given
        fromCard.setStatus(CardStatus.BLOCKED);
        when(cardService.findCardByIdAndOwner(1L, testUser)).thenReturn(fromCard);
        when(cardService.findCardByIdAndOwner(2L, testUser)).thenReturn(toCard);

        // When & Then
        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> transferService.createTransfer(transferRequest, testUser)
        );
        
        assertEquals("Карта отправителя заблокирована или истекла", exception.getMessage());
    }

    @Test
    void createTransfer_ShouldThrowBusinessException_WhenToCardBlocked() {
        // Given
        toCard.setStatus(CardStatus.BLOCKED);
        when(cardService.findCardByIdAndOwner(1L, testUser)).thenReturn(fromCard);
        when(cardService.findCardByIdAndOwner(2L, testUser)).thenReturn(toCard);

        // When & Then
        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> transferService.createTransfer(transferRequest, testUser)
        );
        
        assertEquals("Карта получателя заблокирована или истекла", exception.getMessage());
    }

    @Test
    void createTransfer_ShouldThrowInsufficientFundsException_WhenNotEnoughBalance() {
        // Given
        transferRequest.setAmount(new BigDecimal("1500.00")); // More than available
        when(cardService.findCardByIdAndOwner(1L, testUser)).thenReturn(fromCard);
        when(cardService.findCardByIdAndOwner(2L, testUser)).thenReturn(toCard);

        // When & Then
        InsufficientFundsException exception = assertThrows(
                InsufficientFundsException.class,
                () -> transferService.createTransfer(transferRequest, testUser)
        );
        
        assertTrue(exception.getMessage().contains("Недостаточно средств"));
    }

    @Test
    void createTransfer_ShouldThrowBusinessException_WhenAmountIsZero() {
        // Given
        transferRequest.setAmount(BigDecimal.ZERO);
        when(cardService.findCardByIdAndOwner(1L, testUser)).thenReturn(fromCard);
        when(cardService.findCardByIdAndOwner(2L, testUser)).thenReturn(toCard);

        // When & Then
        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> transferService.createTransfer(transferRequest, testUser)
        );
        
        assertEquals("Сумма перевода должна быть положительной", exception.getMessage());
    }

    @Test
    void createTransfer_ShouldThrowBusinessException_WhenAmountIsNegative() {
        // Given
        transferRequest.setAmount(new BigDecimal("-100.00"));
        when(cardService.findCardByIdAndOwner(1L, testUser)).thenReturn(fromCard);
        when(cardService.findCardByIdAndOwner(2L, testUser)).thenReturn(toCard);

        // When & Then
        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> transferService.createTransfer(transferRequest, testUser)
        );
        
        assertEquals("Сумма перевода должна быть положительной", exception.getMessage());
    }
}

