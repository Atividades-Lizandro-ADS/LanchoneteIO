package com.lanches.LanchoneteIO.model;

import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Data
@Table(name = "itenscarrinho")
@AllArgsConstructor
@NoArgsConstructor
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "id")
public class ItemCarrinho {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "cart_id", nullable = false)
    private Carrinho cart;

    @ManyToOne
    @JoinColumn(name = "product_id", nullable = false)
    private Produto product;

    @Column
    private Integer quantity;

    @Column
    private BigDecimal unitPrice;

    @Column(name = "data_adicao")
    private LocalDateTime addedAt = LocalDateTime.now();

}
