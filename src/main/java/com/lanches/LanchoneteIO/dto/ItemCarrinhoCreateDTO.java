package com.lanches.LanchoneteIO.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ItemCarrinhoCreateDTO {
    @NotNull(message = "O id do produto é obrigatório")
    private Long productId;

    @NotNull(message = "A quantidade de itens é obrigatória")
    @Min(value = 1, message = "Quantidade deve ser maior que 0")
    private Integer quantity;
}
