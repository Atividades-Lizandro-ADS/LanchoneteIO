package com.lanches.LanchoneteIO.model;

import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Data
@Table(name = "itensrecibo")
@NoArgsConstructor
@AllArgsConstructor
public class ItemRecibo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "receipt_id")
    private Recibo receipt;

    @ManyToOne
    @JoinColumn(name = "product_id")
    private Produto product;

    @Column(nullable = false)
    private Integer quantity;

    @Column(nullable = false)
    private BigDecimal unitPrice;

    public BigDecimal getSubtotal(){
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
}
