package com.example.bankcards.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Ответ с постраничными данными")
public class PageResponse<T> {
    
    @Schema(description = "Содержимое страницы")
    private List<T> content;
    
    @Schema(description = "Номер страницы (начиная с 0)", example = "0")
    private int pageNumber;
    
    @Schema(description = "Размер страницы", example = "20")
    private int pageSize;
    
    @Schema(description = "Общее количество элементов", example = "100")
    private long totalElements;
    
    @Schema(description = "Общее количество страниц", example = "5")
    private int totalPages;
    
    @Schema(description = "Это первая страница", example = "true")
    private boolean first;
    
    @Schema(description = "Это последняя страница", example = "false")
    private boolean last;
    
    @Schema(description = "Есть ли следующая страница", example = "true")
    private boolean hasNext;
    
    @Schema(description = "Есть ли предыдущая страница", example = "false")
    private boolean hasPrevious;
}

