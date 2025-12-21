package com.lanches.LanchoneteIO.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProdutoCreateDTO {
    @NotBlank(message = "Produto deve ter um nome")
    private String name;
    private String description;

    @NotNull(message = "Produto deve ter um preço")
    @DecimalMin(value = "0.01",inclusive = true,
            message = "Produto deve ter um valor maior que 0")
    private java.math.BigDecimal price;

    @Min(value = 1, message = "Produto deve ter pelo menos 1 item máximo")
    private Integer maxLimit;
    private Boolean available;

}
