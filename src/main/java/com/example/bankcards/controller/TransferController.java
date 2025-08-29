package com.example.bankcards.controller;

import com.example.bankcards.dto.PageResponse;
import com.example.bankcards.dto.TransferRequest;
import com.example.bankcards.dto.TransferResponse;
import com.example.bankcards.entity.User;
import com.example.bankcards.service.TransferService;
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
@RequestMapping("/api/transfers")
@RequiredArgsConstructor
@Tag(name = "Переводы", description = "API для управления переводами между картами")
public class TransferController {

    private final TransferService transferService;

    @PostMapping
    @Operation(summary = "Создать перевод", 
               description = "Создание перевода между картами пользователя")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Перевод успешно выполнен"),
            @ApiResponse(responseCode = "400", description = "Некорректные данные запроса или недостаточно средств"),
            @ApiResponse(responseCode = "404", description = "Карта не найдена"),
            @ApiResponse(responseCode = "401", description = "Пользователь не аутентифицирован")
    })
    public ResponseEntity<TransferResponse> createTransfer(
            @Valid @RequestBody TransferRequest request,
            @AuthenticationPrincipal User currentUser) {
        TransferResponse response = transferService.createTransfer(request, currentUser);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "Получить историю переводов пользователя", 
               description = "Получение списка всех переводов текущего пользователя")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "История переводов получена"),
            @ApiResponse(responseCode = "401", description = "Пользователь не аутентифицирован")
    })
    public ResponseEntity<PageResponse<TransferResponse>> getUserTransfers(
            @Parameter(description = "Параметры пагинации")
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable,
            @AuthenticationPrincipal User currentUser) {
        
        PageResponse<TransferResponse> response = transferService.getUserTransfers(currentUser, pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/cards/{cardId}")
    @Operation(summary = "Получить переводы по карте", 
               description = "Получение списка переводов для конкретной карты")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Переводы по карте получены"),
            @ApiResponse(responseCode = "404", description = "Карта не найдена"),
            @ApiResponse(responseCode = "403", description = "Недостаточно прав доступа"),
            @ApiResponse(responseCode = "401", description = "Пользователь не аутентифицирован")
    })
    public ResponseEntity<PageResponse<TransferResponse>> getCardTransfers(
            @Parameter(description = "ID карты") @PathVariable Long cardId,
            @Parameter(description = "Параметры пагинации")
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable,
            @AuthenticationPrincipal User currentUser) {
        
        PageResponse<TransferResponse> response = transferService.getCardTransfers(cardId, currentUser, pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{transferId}")
    @Operation(summary = "Получить перевод по ID", 
               description = "Получение информации о конкретном переводе")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Информация о переводе получена"),
            @ApiResponse(responseCode = "404", description = "Перевод не найден"),
            @ApiResponse(responseCode = "403", description = "Недостаточно прав доступа"),
            @ApiResponse(responseCode = "401", description = "Пользователь не аутентифицирован")
    })
    public ResponseEntity<TransferResponse> getTransfer(
            @Parameter(description = "ID перевода") @PathVariable Long transferId,
            @AuthenticationPrincipal User currentUser) {
        TransferResponse response = transferService.getTransferById(transferId, currentUser);
        return ResponseEntity.ok(response);
    }
}

