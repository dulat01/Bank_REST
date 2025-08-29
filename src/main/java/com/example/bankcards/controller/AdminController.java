package com.example.bankcards.controller;

import com.example.bankcards.dto.CardResponse;
import com.example.bankcards.dto.PageResponse;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.User;
import com.example.bankcards.service.CardService;
import com.example.bankcards.service.UserService;
import com.example.bankcards.dto.UserResponse;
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
    private final UserService userService;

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

    // ==================== УПРАВЛЕНИЕ ПОЛЬЗОВАТЕЛЯМИ ====================

    @GetMapping("/users")
    @Operation(summary = "Получить всех пользователей", 
               description = "Получение списка всех пользователей в системе (только для администраторов)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Список пользователей получен"),
            @ApiResponse(responseCode = "403", description = "Недостаточно прав доступа"),
            @ApiResponse(responseCode = "401", description = "Пользователь не аутентифицирован")
    })
    public ResponseEntity<PageResponse<UserResponse>> getAllUsers(
            @Parameter(description = "Поиск по имени, email или логину")
            @RequestParam(required = false) String search,
            @Parameter(description = "Фильтр по статусу активности")
            @RequestParam(required = false) Boolean enabled,
            @Parameter(description = "Параметры пагинации")
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        
        PageResponse<UserResponse> response = userService.getAllUsers(search, enabled, pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/users/{userId}")
    @Operation(summary = "Получить пользователя по ID", 
               description = "Получение информации о пользователе по ID (только для администраторов)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Информация о пользователе получена"),
            @ApiResponse(responseCode = "404", description = "Пользователь не найден"),
            @ApiResponse(responseCode = "403", description = "Недостаточно прав доступа"),
            @ApiResponse(responseCode = "401", description = "Пользователь не аутентифицирован")
    })
    public ResponseEntity<UserResponse> getUserById(
            @Parameter(description = "ID пользователя") @PathVariable Long userId) {
        UserResponse response = userService.getUserById(userId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/users/{userId}/enable")
    @Operation(summary = "Активировать пользователя", 
               description = "Активация заблокированного пользователя (только для администраторов)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Пользователь успешно активирован"),
            @ApiResponse(responseCode = "404", description = "Пользователь не найден"),
            @ApiResponse(responseCode = "403", description = "Недостаточно прав доступа"),
            @ApiResponse(responseCode = "401", description = "Пользователь не аутентифицирован")
    })
    public ResponseEntity<UserResponse> enableUser(
            @Parameter(description = "ID пользователя") @PathVariable Long userId) {
        UserResponse response = userService.updateUserStatus(userId, true);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/users/{userId}/disable")
    @Operation(summary = "Заблокировать пользователя", 
               description = "Блокировка пользователя администратором (только для администраторов)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Пользователь успешно заблокирован"),
            @ApiResponse(responseCode = "404", description = "Пользователь не найден"),
            @ApiResponse(responseCode = "403", description = "Недостаточно прав доступа"),
            @ApiResponse(responseCode = "401", description = "Пользователь не аутентифицирован")
    })
    public ResponseEntity<UserResponse> disableUser(
            @Parameter(description = "ID пользователя") @PathVariable Long userId) {
        UserResponse response = userService.updateUserStatus(userId, false);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/users/{userId}")
    @Operation(summary = "Удалить пользователя", 
               description = "Полное удаление пользователя из системы (только для администраторов)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Пользователь успешно удален"),
            @ApiResponse(responseCode = "404", description = "Пользователь не найден"),
            @ApiResponse(responseCode = "400", description = "Невозможно удалить пользователя с активными картами"),
            @ApiResponse(responseCode = "403", description = "Недостаточно прав доступа"),
            @ApiResponse(responseCode = "401", description = "Пользователь не аутентифицирован")
    })
    public ResponseEntity<Void> deleteUser(
            @Parameter(description = "ID пользователя") @PathVariable Long userId) {
        userService.deleteUser(userId);
        return ResponseEntity.noContent().build();
    }
}

