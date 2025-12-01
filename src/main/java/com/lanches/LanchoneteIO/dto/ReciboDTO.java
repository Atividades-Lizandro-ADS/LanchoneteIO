package com.lanches.LanchoneteIO.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReciboDTO {
    private Long id;
    private Long userId;
    private String userName;
    private List<ItemReciboDTO> items;
    private java.math.BigDecimal totalValue;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}