package com.lanches.LanchoneteIO.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProdutoCreateDTO {
    private String name;
    private String description;
    private java.math.BigDecimal price;
    private Integer maxLimit;
    private Boolean available;

}
