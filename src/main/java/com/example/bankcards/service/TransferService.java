package com.example.bankcards.service;

import com.example.bankcards.dto.PageResponse;
import com.example.bankcards.dto.TransferRequest;
import com.example.bankcards.dto.TransferResponse;
import com.example.bankcards.dto.UserResponse;
import com.example.bankcards.dto.CardResponse;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.Transfer;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.BusinessException;
import com.example.bankcards.exception.EntityNotFoundException;
import com.example.bankcards.exception.InsufficientFundsException;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.TransferRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class TransferService {

    private final TransferRepository transferRepository;
    private final CardRepository cardRepository;
    private final CardService cardService;

    public TransferResponse createTransfer(TransferRequest request, User currentUser) {
        log.info("Creating transfer from card {} to card {} for user: {}", 
                request.getFromCardId(), request.getToCardId(), currentUser.getUsername());
        
        // Проверяем, что карты принадлежат текущему пользователю
        Card fromCard = cardService.findCardByIdAndOwner(request.getFromCardId(), currentUser);
        Card toCard = cardService.findCardByIdAndOwner(request.getToCardId(), currentUser);
        
        // Базовые проверки
        validateTransfer(request, fromCard, toCard);
        
        // Выполняем перевод
        performTransfer(fromCard, toCard, request.getAmount());
        
        // Создаем запись о переводе
        Transfer transfer = Transfer.builder()
                .fromCard(fromCard)
                .toCard(toCard)
                .amount(request.getAmount())
                .description(request.getDescription())
                .build();
        
        Transfer savedTransfer = transferRepository.save(transfer);
        
        log.info("Transfer {} created successfully", savedTransfer.getId());
        
        return convertToTransferResponse(savedTransfer);
    }

    @Transactional(readOnly = true)
    public PageResponse<TransferResponse> getUserTransfers(User currentUser, Pageable pageable) {
        log.info("Getting transfers for user: {}", currentUser.getUsername());
        
        Page<Transfer> transferPage = transferRepository.findByUserId(currentUser.getId(), pageable);
        
        return convertToPageResponse(transferPage);
    }

    @Transactional(readOnly = true)
    public PageResponse<TransferResponse> getCardTransfers(Long cardId, User currentUser, Pageable pageable) {
        log.info("Getting transfers for card: {} by user: {}", cardId, currentUser.getUsername());
        
        // Проверяем, что карта принадлежит пользователю
        Card card = cardService.findCardByIdAndOwner(cardId, currentUser);
        
        Page<Transfer> transferPage = transferRepository.findByCard(card, pageable);
        
        return convertToPageResponse(transferPage);
    }

    @Transactional(readOnly = true)
    public TransferResponse getTransferById(Long transferId, User currentUser) {
        Transfer transfer = transferRepository.findById(transferId)
                .orElseThrow(() -> new EntityNotFoundException("Перевод", transferId));
        
        // Проверяем, что перевод связан с картами пользователя
        if (!transfer.getFromCard().getOwner().getId().equals(currentUser.getId()) &&
            !transfer.getToCard().getOwner().getId().equals(currentUser.getId())) {
            throw new EntityNotFoundException("Перевод", transferId);
        }
        
        return convertToTransferResponse(transfer);
    }

    private void validateTransfer(TransferRequest request, Card fromCard, Card toCard) {
        // Проверяем, что карты разные
        if (request.getFromCardId().equals(request.getToCardId())) {
            throw new BusinessException("Нельзя переводить средства на ту же карту");
        }
        
        // Проверяем статус карт
        if (fromCard.getStatus() != CardStatus.ACTIVE) {
            throw new BusinessException("Карта отправителя заблокирована или истекла");
        }
        
        if (toCard.getStatus() != CardStatus.ACTIVE) {
            throw new BusinessException("Карта получателя заблокирована или истекла");
        }
        
        // Проверяем сумму
        if (request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("Сумма перевода должна быть положительной");
        }
        
        // Проверяем баланс
        if (fromCard.getBalance().compareTo(request.getAmount()) < 0) {
            throw new InsufficientFundsException(fromCard.getBalance(), request.getAmount());
        }
    }

    private void performTransfer(Card fromCard, Card toCard, BigDecimal amount) {
        // Списываем с карты отправителя
        fromCard.setBalance(fromCard.getBalance().subtract(amount));
        
        // Зачисляем на карту получателя
        toCard.setBalance(toCard.getBalance().add(amount));
        
        // Сохраняем изменения
        cardRepository.save(fromCard);
        cardRepository.save(toCard);
        
        log.info("Transfer completed: {} transferred from card {} to card {}", 
                amount, fromCard.getId(), toCard.getId());
    }

    private TransferResponse convertToTransferResponse(Transfer transfer) {
        return TransferResponse.builder()
                .id(transfer.getId())
                .fromCard(convertToCardResponse(transfer.getFromCard()))
                .toCard(convertToCardResponse(transfer.getToCard()))
                .amount(transfer.getAmount())
                .description(transfer.getDescription())
                .createdAt(transfer.getCreatedAt())
                .build();
    }

    private CardResponse convertToCardResponse(Card card) {
        return CardResponse.builder()
                .id(card.getId())
                .maskedNumber(card.getMaskedNumber())
                .expiryDate(card.getExpiryDate())
                .status(card.getStatus())
                .balance(card.getBalance())
                .owner(convertToUserResponse(card.getOwner()))
                .createdAt(card.getCreatedAt())
                .updatedAt(card.getUpdatedAt())
                .build();
    }

    private UserResponse convertToUserResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .role(user.getRole())
                .enabled(user.isEnabled())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }

    private PageResponse<TransferResponse> convertToPageResponse(Page<Transfer> transferPage) {
        return PageResponse.<TransferResponse>builder()
                .content(transferPage.getContent().stream()
                        .map(this::convertToTransferResponse)
                        .toList())
                .pageNumber(transferPage.getNumber())
                .pageSize(transferPage.getSize())
                .totalElements(transferPage.getTotalElements())
                .totalPages(transferPage.getTotalPages())
                .first(transferPage.isFirst())
                .last(transferPage.isLast())
                .hasNext(transferPage.hasNext())
                .hasPrevious(transferPage.hasPrevious())
                .build();
    }
}

