package com.example.bankcards.controller;

import com.example.bankcards.dto.*;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.User;
import com.example.bankcards.service.CardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cards")
@RequiredArgsConstructor
@Tag(name = "Карты", description = "API для управления банковскими картами")
public class CardController {

    private final CardService cardService;

    @PostMapping
    @Operation(summary = "Создать карту", description = "Создание новой банковской карты")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Карта успешно создана"),
            @ApiResponse(responseCode = "400", description = "Некорректные данные запроса"),
            @ApiResponse(responseCode = "401", description = "Пользователь не аутентифицирован")
    })
    public ResponseEntity<CardResponse> createCard(
            @Valid @RequestBody CardRequest request,
            @AuthenticationPrincipal User currentUser) {
        CardResponse response = cardService.createCard(request, currentUser);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "Получить список карт пользователя", 
               description = "Получение списка карт текущего пользователя с возможностью фильтрации и поиска")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Список карт получен"),
            @ApiResponse(responseCode = "401", description = "Пользователь не аутентифицирован")
    })
    public ResponseEntity<PageResponse<CardResponse>> getUserCards(
            @Parameter(description = "Фильтр по статусу карты")
            @RequestParam(required = false) CardStatus status,
            @Parameter(description = "Поиск по номеру карты или ID")
            @RequestParam(required = false) String search,
            @Parameter(description = "Параметры пагинации")
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable,
            @AuthenticationPrincipal User currentUser) {
        
        PageResponse<CardResponse> response = cardService.getUserCards(currentUser, status, search, pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{cardId}")
    @Operation(summary = "Получить карту по ID", description = "Получение информации о конкретной карте")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Информация о карте получена"),
            @ApiResponse(responseCode = "404", description = "Карта не найдена"),
            @ApiResponse(responseCode = "403", description = "Недостаточно прав доступа"),
            @ApiResponse(responseCode = "401", description = "Пользователь не аутентифицирован")
    })
    public ResponseEntity<CardResponse> getCard(
            @Parameter(description = "ID карты") @PathVariable Long cardId,
            @AuthenticationPrincipal User currentUser) {
        CardResponse response = cardService.getCardById(cardId, currentUser);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{cardId}")
    @Operation(summary = "Обновить карту", description = "Обновление информации о карте")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Карта успешно обновлена"),
            @ApiResponse(responseCode = "404", description = "Карта не найдена"),
            @ApiResponse(responseCode = "403", description = "Недостаточно прав доступа"),
            @ApiResponse(responseCode = "400", description = "Некорректные данные запроса"),
            @ApiResponse(responseCode = "401", description = "Пользователь не аутентифицирован")
    })
    public ResponseEntity<CardResponse> updateCard(
            @Parameter(description = "ID карты") @PathVariable Long cardId,
            @Valid @RequestBody CardUpdateRequest request,
            @AuthenticationPrincipal User currentUser) {
        CardResponse response = cardService.updateCard(cardId, request, currentUser);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{cardId}/block")
    @Operation(summary = "Заблокировать карту", description = "Блокировка карты пользователем")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Карта успешно заблокирована"),
            @ApiResponse(responseCode = "404", description = "Карта не найдена"),
            @ApiResponse(responseCode = "403", description = "Недостаточно прав доступа"),
            @ApiResponse(responseCode = "401", description = "Пользователь не аутентифицирован")
    })
    public ResponseEntity<CardResponse> blockCard(
            @Parameter(description = "ID карты") @PathVariable Long cardId,
            @AuthenticationPrincipal User currentUser) {
        CardResponse response = cardService.blockCard(cardId, currentUser);
        return ResponseEntity.ok(response);
    }
}

