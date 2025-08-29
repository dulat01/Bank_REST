package com.example.bankcards.service;

import com.example.bankcards.dto.*;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.Role;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.BusinessException;
import com.example.bankcards.exception.EntityNotFoundException;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.util.CardNumberUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class CardService {

    private final CardRepository cardRepository;
    private final UserRepository userRepository;
    private final CardNumberUtil cardNumberUtil;

    public CardResponse createCard(CardRequest request, User currentUser) {
        log.info("Creating card for user: {}", currentUser.getUsername());
        
        User owner = currentUser;
        
        // Если текущий пользователь - админ и указан ownerId, использовать его
        if (currentUser.getRole() == Role.ADMIN && request.getOwnerId() != null) {
            owner = userRepository.findById(request.getOwnerId())
                    .orElseThrow(() -> new EntityNotFoundException("Пользователь", request.getOwnerId()));
        }
        
        String cardNumber = cardNumberUtil.generateCardNumber();
        
        // Проверяем уникальность номера карты
        while (cardRepository.existsByCardNumber(cardNumberUtil.encrypt(cardNumber))) {
            cardNumber = cardNumberUtil.generateCardNumber();
        }
        
        Card card = Card.builder()
                .cardNumber(cardNumberUtil.encrypt(cardNumber))
                .maskedNumber(cardNumberUtil.maskCardNumber(cardNumber))
                .expiryDate(request.getExpiryDate())
                .status(CardStatus.ACTIVE)
                .balance(request.getInitialBalance())
                .owner(owner)
                .build();
        
        Card savedCard = cardRepository.save(card);
        
        log.info("Card created successfully with ID: {}", savedCard.getId());
        
        return convertToCardResponse(savedCard);
    }

    @Transactional(readOnly = true)
    public PageResponse<CardResponse> getUserCards(User currentUser, CardStatus status, 
                                                  String search, Pageable pageable) {
        log.info("Getting cards for user: {}", currentUser.getUsername());
        
        Page<Card> cardPage;
        
        if (search != null && !search.trim().isEmpty()) {
            cardPage = cardRepository.findByOwnerAndSearch(currentUser, search.trim(), pageable);
        } else if (status != null) {
            cardPage = cardRepository.findByOwnerAndStatus(currentUser, status, pageable);
        } else {
            cardPage = cardRepository.findByOwner(currentUser, pageable);
        }
        
        return convertToPageResponse(cardPage);
    }

    @Transactional(readOnly = true)
    public PageResponse<CardResponse> getAllCards(CardStatus status, String search, Pageable pageable) {
        log.info("Getting all cards with status: {} and search: {}", status, search);
        
        Page<Card> cardPage;
        
        if (search != null && !search.trim().isEmpty() && status != null) {
            cardPage = cardRepository.findByStatusAndSearch(status, search.trim(), pageable);
        } else if (search != null && !search.trim().isEmpty()) {
            cardPage = cardRepository.findBySearch(search.trim(), pageable);
        } else if (status != null) {
            cardPage = cardRepository.findByStatus(status, pageable);
        } else {
            cardPage = cardRepository.findAll(pageable);
        }
        
        return convertToPageResponse(cardPage);
    }

    @Transactional(readOnly = true)
    public CardResponse getCardById(Long cardId, User currentUser) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new EntityNotFoundException("Карта", cardId));
        
        // Проверяем права доступа
        if (currentUser.getRole() != Role.ADMIN && !card.getOwner().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("Недостаточно прав для просмотра этой карты");
        }
        
        return convertToCardResponse(card);
    }

    public CardResponse updateCard(Long cardId, CardUpdateRequest request, User currentUser) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new EntityNotFoundException("Карта", cardId));
        
        // Проверяем права доступа
        if (currentUser.getRole() != Role.ADMIN && !card.getOwner().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("Недостаточно прав для обновления этой карты");
        }
        
        // Обновляем поля если они указаны
        if (request.getExpiryDate() != null) {
            if (request.getExpiryDate().isBefore(LocalDate.now())) {
                throw new BusinessException("Дата истечения не может быть в прошлом");
            }
            card.setExpiryDate(request.getExpiryDate());
        }
        
        if (request.getStatus() != null) {
            // Только админ может менять статус карты
            if (currentUser.getRole() != Role.ADMIN) {
                // Пользователь может только заблокировать свою карту
                if (request.getStatus() != CardStatus.BLOCKED) {
                    throw new AccessDeniedException("Пользователь может только заблокировать карту");
                }
            }
            card.setStatus(request.getStatus());
        }
        
        Card savedCard = cardRepository.save(card);
        
        log.info("Card {} updated successfully", cardId);
        
        return convertToCardResponse(savedCard);
    }

    public void deleteCard(Long cardId, User currentUser) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new EntityNotFoundException("Карта", cardId));
        
        // Только админ может удалять карты
        if (currentUser.getRole() != Role.ADMIN) {
            throw new AccessDeniedException("Недостаточно прав для удаления карты");
        }
        
        cardRepository.delete(card);
        
        log.info("Card {} deleted successfully", cardId);
    }

    public CardResponse blockCard(Long cardId, User currentUser) {
        CardUpdateRequest request = new CardUpdateRequest();
        request.setStatus(CardStatus.BLOCKED);
        
        return updateCard(cardId, request, currentUser);
    }

    public CardResponse activateCard(Long cardId, User currentUser) {
        // Только админ может активировать карты
        if (currentUser.getRole() != Role.ADMIN) {
            throw new AccessDeniedException("Недостаточно прав для активации карты");
        }
        
        CardUpdateRequest request = new CardUpdateRequest();
        request.setStatus(CardStatus.ACTIVE);
        
        return updateCard(cardId, request, currentUser);
    }

    @Transactional(readOnly = true)
    public Card findCardByIdAndOwner(Long cardId, User owner) {
        return cardRepository.findById(cardId)
                .filter(card -> card.getOwner().getId().equals(owner.getId()))
                .orElseThrow(() -> new EntityNotFoundException("Карта", cardId));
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

    private PageResponse<CardResponse> convertToPageResponse(Page<Card> cardPage) {
        return PageResponse.<CardResponse>builder()
                .content(cardPage.getContent().stream()
                        .map(this::convertToCardResponse)
                        .toList())
                .pageNumber(cardPage.getNumber())
                .pageSize(cardPage.getSize())
                .totalElements(cardPage.getTotalElements())
                .totalPages(cardPage.getTotalPages())
                .first(cardPage.isFirst())
                .last(cardPage.isLast())
                .hasNext(cardPage.hasNext())
                .hasPrevious(cardPage.hasPrevious())
                .build();
    }
}
