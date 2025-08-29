package com.example.bankcards.controller;

import com.example.bankcards.dto.CardResponse;
import com.example.bankcards.dto.PageResponse;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.User;
import com.example.bankcards.service.CardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Администрирование", description = "API для администраторов")
public class AdminController {

    private final CardService cardService;

    @GetMapping("/cards")
    @Operation(summary = "Получить все карты", 
               description = "Получение списка всех карт в системе (только для администраторов)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Список карт получен"),
            @ApiResponse(responseCode = "403", description = "Недостаточно прав доступа"),
            @ApiResponse(responseCode = "401", description = "Пользователь не аутентифицирован")
    })
    public ResponseEntity<PageResponse<CardResponse>> getAllCards(
            @Parameter(description = "Фильтр по статусу карты")
            @RequestParam(required = false) CardStatus status,
            @Parameter(description = "Поиск по номеру карты или владельцу")
            @RequestParam(required = false) String search,
            @Parameter(description = "Параметры пагинации")
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        
        PageResponse<CardResponse> response = cardService.getAllCards(status, search, pageable);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/cards/{cardId}/activate")
    @Operation(summary = "Активировать карту", 
               description = "Активация заблокированной карты (только для администраторов)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Карта успешно активирована"),
            @ApiResponse(responseCode = "404", description = "Карта не найдена"),
            @ApiResponse(responseCode = "403", description = "Недостаточно прав доступа"),
            @ApiResponse(responseCode = "401", description = "Пользователь не аутентифицирован")
    })
    public ResponseEntity<CardResponse> activateCard(
            @Parameter(description = "ID карты") @PathVariable Long cardId,
            @AuthenticationPrincipal User currentUser) {
        CardResponse response = cardService.activateCard(cardId, currentUser);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/cards/{cardId}/block")
    @Operation(summary = "Заблокировать карту", 
               description = "Блокировка карты администратором")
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

    @DeleteMapping("/cards/{cardId}")
    @Operation(summary = "Удалить карту", 
               description = "Полное удаление карты из системы (только для администраторов)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Карта успешно удалена"),
            @ApiResponse(responseCode = "404", description = "Карта не найдена"),
            @ApiResponse(responseCode = "403", description = "Недостаточно прав доступа"),
            @ApiResponse(responseCode = "401", description = "Пользователь не аутентифицирован")
    })
    public ResponseEntity<Void> deleteCard(
            @Parameter(description = "ID карты") @PathVariable Long cardId,
            @AuthenticationPrincipal User currentUser) {
        cardService.deleteCard(cardId, currentUser);
        return ResponseEntity.noContent().build();
    }
}

