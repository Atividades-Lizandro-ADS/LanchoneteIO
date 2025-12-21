package com.lanches.LanchoneteIO.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProdutoDTO {
    private Long id;
    private String name;
    private String description;
    private java.math.BigDecimal price;
    private Integer maxLimit;
    private Boolean available;
    private LocalDateTime createdAt;
}
